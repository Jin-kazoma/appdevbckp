package com.example.classschedulereminderapplication.data

import android.util.Base64
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * Sends an email through Gmail (SMTP over SSL). No server of our own is needed.
 *
 * SETUP: fill in the two lines below with a THROWAWAY Gmail account and its 16-letter
 * App Password (Google Account > Security > 2-Step Verification > App passwords).
 * These two values are stored inside the APK, so never use your personal account.
 */
object EmailSender {
    const val SENDER_EMAIL = "gudacliffordbomitivo@gmail.com"
    const val SENDER_APP_PASSWORD = "rsog rhkm gucx swza"

    private const val HOST = "smtp.gmail.com"
    private const val PORT = 465

    fun isConfigured(): Boolean =
        SENDER_EMAIL.contains("@") && !SENDER_EMAIL.startsWith("YOUR_") &&
                !SENDER_APP_PASSWORD.startsWith("YOUR_")

    /** Blocking. Call it from a background thread. Returns true if the email was accepted. */
    fun send(to: String, subject: String, body: String): Boolean {
        try {
            val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
            val socket = factory.createSocket(HOST, PORT) as SSLSocket
            socket.use {
                it.soTimeout = 20_000
                val params = it.sslParameters
                params.endpointIdentificationAlgorithm = "HTTPS"   // checks the server is really Gmail
                it.sslParameters = params
                it.startHandshake()

                val reader = BufferedReader(InputStreamReader(it.getInputStream(), "UTF-8"))
                val writer = BufferedWriter(OutputStreamWriter(it.getOutputStream(), "UTF-8"))

                expect(reader, 220)
                command(writer, "EHLO localhost")
                expect(reader, 250)

                command(writer, "AUTH LOGIN")
                expect(reader, 334)
                command(writer, b64(SENDER_EMAIL))
                expect(reader, 334)
                command(writer, b64(SENDER_APP_PASSWORD.replace(" ", "")))
                expect(reader, 235)

                command(writer, "MAIL FROM:<$SENDER_EMAIL>")
                expect(reader, 250)
                command(writer, "RCPT TO:<$to>")
                expect(reader, 250, 251)
                command(writer, "DATA")
                expect(reader, 354)

                val encodedBody = Base64.encodeToString(body.toByteArray(Charsets.UTF_8), Base64.CRLF)
                val message = buildString {
                    append("From: Class Schedule Reminder <$SENDER_EMAIL>\r\n")
                    append("To: <$to>\r\n")
                    append("Subject: =?UTF-8?B?${b64(subject)}?=\r\n")
                    append("MIME-Version: 1.0\r\n")
                    append("Content-Type: text/plain; charset=UTF-8\r\n")
                    append("Content-Transfer-Encoding: base64\r\n")
                    append("\r\n")
                    append(encodedBody)
                    if (!encodedBody.endsWith("\r\n")) append("\r\n")
                    append(".\r\n")
                }
                writer.write(message)
                writer.flush()
                expect(reader, 250)

                command(writer, "QUIT")
            }
            return true
        } catch (e: Exception) {
            return false
        }
    }

    private fun b64(text: String): String =
        Base64.encodeToString(text.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)

    private fun command(writer: BufferedWriter, text: String) {
        writer.write(text + "\r\n")
        writer.flush()
    }

    /** Reads one server reply (it can have several lines) and gives its 3-digit code. */
    private fun readReply(reader: BufferedReader): Int {
        var code = -1
        while (true) {
            val line = reader.readLine() ?: throw IOException("Connection closed")
            if (line.length >= 3) code = line.substring(0, 3).toIntOrNull() ?: -1
            if (line.length < 4 || line[3] != '-') return code
        }
    }

    private fun expect(reader: BufferedReader, vararg allowed: Int) {
        val code = readReply(reader)
        if (code !in allowed) throw IOException("Unexpected reply $code")
    }
}