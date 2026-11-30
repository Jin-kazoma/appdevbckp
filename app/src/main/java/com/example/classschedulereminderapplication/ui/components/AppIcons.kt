package com.example.classschedulereminderapplication.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Line icons used across the app (Lucide style, same as the Figma file).
 * They are drawn in black; set the color where you use them with Icon(tint = ...).
 */
object AppIcons {
    val House: ImageVector by lazy {
        icon(
            "House",
            "M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8",
            "M3 10a2 2 0 0 1 .709-1.528l7-5.999a2 2 0 0 1 2.582 0l7 5.999A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"
        )
    }

    val CalendarDays: ImageVector by lazy {
        icon(
            "CalendarDays",
            "M8 2v4", "M16 2v4",
            "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z",
            "M3 10h18",
            "M8 14h.01", "M12 14h.01", "M16 14h.01",
            "M8 18h.01", "M12 18h.01", "M16 18h.01"
        )
    }

    val Settings: ImageVector by lazy {
        icon(
            "Settings",
            "M9.671 4.136a2.34 2.34 0 0 1 4.659 0 2.34 2.34 0 0 0 3.319 1.915 2.34 2.34 0 0 1 2.33 4.033 2.34 2.34 0 0 0 0 3.831 2.34 2.34 0 0 1-2.33 4.033 2.34 2.34 0 0 0-3.319 1.915 2.34 2.34 0 0 1-4.659 0 2.34 2.34 0 0 0-3.32-1.915 2.34 2.34 0 0 1-2.33-4.033 2.34 2.34 0 0 0 0-3.831A2.34 2.34 0 0 1 6.35 6.051a2.34 2.34 0 0 0 3.319-1.915",
            "M12 9a3 3 0 1 0 0 6a3 3 0 1 0 0-6z"
        )
    }

    val Plus: ImageVector by lazy { icon("Plus", "M5 12h14", "M12 5v14") }

    val Clock: ImageVector by lazy {
        icon("Clock", "M12 2a10 10 0 1 0 0 20a10 10 0 1 0 0-20z", "M12 6v6l4 2")
    }

    val MapPin: ImageVector by lazy {
        icon(
            "MapPin",
            "M20 10c0 4.993-5.539 10.193-7.399 11.799a1 1 0 0 1-1.202 0C9.539 20.193 4 14.993 4 10a8 8 0 0 1 16 0",
            "M12 7a3 3 0 1 0 0 6a3 3 0 1 0 0-6z"
        )
    }

    val ChevronRight: ImageVector by lazy { icon("ChevronRight", "m9 18 6-6-6-6") }

    val Bell: ImageVector by lazy {
        icon(
            "Bell",
            "M10.268 21a2 2 0 0 0 3.464 0",
            "M3.262 15.326A1 1 0 0 0 4 17h16a1 1 0 0 0 .74-1.673C19.41 13.956 18 12.499 18 8A6 6 0 0 0 6 8c0 4.499-1.411 5.956-2.738 7.326"
        )
    }

    val CalendarPlus: ImageVector by lazy {
        icon(
            "CalendarPlus",
            "M8 2v4", "M16 2v4",
            "M21 13V6a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h8",
            "M3 10h18", "M16 19h6", "M19 16v6"
        )
    }

    val List: ImageVector by lazy {
        icon(
            "List",
            "M3 5h.01", "M3 12h.01", "M3 19h.01",
            "M8 5h13", "M8 12h13", "M8 19h13"
        )
    }

    val CalendarRange: ImageVector by lazy {
        icon(
            "CalendarRange",
            "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z",
            "M16 2v4", "M8 2v4", "M3 10h18",
            "M17 14h-6", "M13 18H7", "M7 14h.01", "M17 18h.01"
        )
    }

    val Calendar: ImageVector by lazy {
        icon(
            "Calendar",
            "M8 2v4", "M16 2v4",
            "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z",
            "M3 10h18"
        )
    }

    val Upload: ImageVector by lazy {
        icon("Upload", "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4", "m17 8-5-5-5 5", "M12 3v12")
    }

    val ChevronDown: ImageVector by lazy { icon("ChevronDown", "m6 9 6 6 6-6") }

    val BellRing: ImageVector by lazy {
        icon(
            "BellRing",
            "M10.268 21a2 2 0 0 0 3.464 0",
            "M22 8c0-2.3-.8-4.3-2-6",
            "M3.262 15.326A1 1 0 0 0 4 17h16a1 1 0 0 0 .74-1.673C19.41 13.956 18 12.499 18 8A6 6 0 0 0 6 8c0 4.499-1.411 5.956-2.738 7.326",
            "M4 2C2.8 3.7 2 5.7 2 8"
        )
    }

    val EllipsisVertical: ImageVector by lazy {
        icon("EllipsisVertical", "M12 12h.01", "M12 5h.01", "M12 19h.01")
    }

    val UserRound: ImageVector by lazy {
        icon("UserRound", "M20 21a8 8 0 0 0-16 0", "M12 3a5 5 0 1 0 0 10a5 5 0 1 0 0-10z")
    }

    val NotebookPen: ImageVector by lazy {
        icon(
            "NotebookPen",
            "M13.4 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-7.4",
            "M2 6h4", "M2 10h4", "M2 14h4", "M2 18h4",
            "M21.378 5.626a1 1 0 1 0-3.004-3.004l-5.01 5.012a2 2 0 0 0-.506.854l-.837 2.87a.5.5 0 0 0 .62.62l2.87-.837a2 2 0 0 0 .854-.506z"
        )
    }

    val Pencil: ImageVector by lazy {
        icon(
            "Pencil",
            "M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 .623.622l4.353-1.32a2 2 0 0 0 .83-.497z",
            "m15 5 4 4"
        )
    }

    val Trash2: ImageVector by lazy {
        icon(
            "Trash2",
            "M3 6h18",
            "M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6",
            "M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2",
            "M10 11v6", "M14 11v6"
        )
    }

    val Lock: ImageVector by lazy {
        icon(
            "Lock",
            "M5 11h14a2 2 0 0 1 2 2v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2z",
            "M7 11V7a5 5 0 0 1 10 0v4"
        )
    }

    val Palette: ImageVector by lazy {
        icon(
            "Palette",
            "M12 22a1 1 0 0 1 0-20 10 9 0 0 1 10 9 5 5 0 0 1-5 5h-2.25a1.75 1.75 0 0 0-1.4 2.8l.3.4a1.75 1.75 0 0 1-1.4 2.8z",
            "M13.5 6.5h.01", "M17.5 10.5h.01", "M6.5 12.5h.01", "M8.5 7.5h.01"
        )
    }

    val Globe: ImageVector by lazy {
        icon(
            "Globe",
            "M12 2a10 10 0 1 0 0 20a10 10 0 1 0 0-20z",
            "M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20",
            "M2 12h20"
        )
    }

    val CircleHelp: ImageVector by lazy {
        icon(
            "CircleHelp",
            "M12 2a10 10 0 1 0 0 20a10 10 0 1 0 0-20z",
            "M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3",
            "M12 17h.01"
        )
    }

    val Info: ImageVector by lazy {
        icon(
            "Info",
            "M12 2a10 10 0 1 0 0 20a10 10 0 1 0 0-20z",
            "M12 16v-4", "M12 8h.01"
        )
    }

    val LogOut: ImageVector by lazy {
        icon(
            "LogOut",
            "M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4",
            "m16 17 5-5-5-5",
            "M21 12H9"
        )
    }

    val Camera: ImageVector by lazy {
        icon(
            "Camera",
            "M13.997 4a2 2 0 0 1 1.76 1.05l.486.9A2 2 0 0 0 18.003 7H20a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V9a2 2 0 0 1 2-2h1.997a2 2 0 0 0 1.759-1.048l.489-.904A2 2 0 0 1 10.004 4z",
            "M12 17a4 4 0 1 0 0-8 4 4 0 0 0 0 8z"
        )
    }

    val IdCard: ImageVector by lazy {
        icon(
            "IdCard",
            "M4 5h16a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z",
            "M16 10h2", "M16 14h2",
            "M6.17 15a3 3 0 0 1 5.66 0",
            "M9 11a2 2 0 1 0 0-4 2 2 0 0 0 0 4z"
        )
    }

    val GraduationCap: ImageVector by lazy {
        icon(
            "GraduationCap",
            "M21.42 10.922a1 1 0 0 0-.019-1.838L12.83 5.18a2 2 0 0 0-1.66 0L2.6 9.08a1 1 0 0 0 0 1.832l8.57 3.908a2 2 0 0 0 1.66 0z",
            "M22 10v6",
            "M6 12.5V16a6 3 0 0 0 12 0v-3.5"
        )
    }

    val BookOpen: ImageVector by lazy {
        icon(
            "BookOpen",
            "M12 7v14",
            "M3 18a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1h5a4 4 0 0 1 4 4 4 4 0 0 1 4-4h5a1 1 0 0 1 1 1v13a1 1 0 0 1-1 1h-6a3 3 0 0 0-3 3 3 3 0 0 0-3-3z"
        )
    }

    val Check: ImageVector by lazy { icon("Check", "M20 6 9 17l-5-5") }

    val Volume2: ImageVector by lazy {
        icon(
            "Volume2",
            "M11 4.702a.705.705 0 0 0-1.203-.498L6.413 7.587A1.4 1.4 0 0 1 5.416 8H3a1 1 0 0 0-1 1v6a1 1 0 0 0 1 1h2.416a1.4 1.4 0 0 1 .997.413l3.383 3.384A.705.705 0 0 0 11 19.298z",
            "M16 9a5 5 0 0 1 0 6",
            "M19.364 18.364a9 9 0 0 0 0-12.728"
        )
    }

    val VolumeX: ImageVector by lazy {
        icon(
            "VolumeX",
            "M11 4.702a.705.705 0 0 0-1.203-.498L6.413 7.587A1.4 1.4 0 0 1 5.416 8H3a1 1 0 0 0-1 1v6a1 1 0 0 0 1 1h2.416a1.4 1.4 0 0 1 .997.413l3.383 3.384A.705.705 0 0 0 11 19.298z",
            "m22 9-6 6",
            "m16 9 6 6"
        )
    }

    val Vibrate: ImageVector by lazy {
        icon(
            "Vibrate",
            "m2 8 2 2-2 2 2 2 2-2",
            "m22 8-2 2 2 2-2 2-2-2",
            "M8 8v8a2 2 0 0 0 2 2h4a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2"
        )
    }

    val Sunrise: ImageVector by lazy {
        icon(
            "Sunrise",
            "M12 2v8", "m4.93 10.93 1.41 1.41", "M2 18h2", "M20 18h2",
            "m19.07 10.93-1.41 1.41", "M22 22H2", "m8 6 4-4 4 4", "M16 18a4 4 0 0 0-8 0"
        )
    }

    val Sparkle: ImageVector by lazy {
        icon(
            "Sparkle",
            "M9.937 15.5A2 2 0 0 0 8.5 14.063l-6.135-1.582a.5.5 0 0 1 0-.962L8.5 9.936A2 2 0 0 0 9.937 8.5l1.582-6.135a.5.5 0 0 1 .963 0L14.063 8.5A2 2 0 0 0 15.5 9.937l6.135 1.581a.5.5 0 0 1 0 .964L15.5 14.063a2 2 0 0 0-1.437 1.437l-1.582 6.135a.5.5 0 0 1-.963 0z"
        )
    }

    val Photo: ImageVector by lazy {
        icon(
            "Photo",
            "M3 5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z",
            "M9 7a2 2 0 1 0 0 4a2 2 0 1 0 0-4",
            "m21 15-3.086-3.086a2 2 0 0 0-2.828 0L6 21"
        )
    }

    val FileUp: ImageVector by lazy {
        icon(
            "FileUp",
            "M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 8v12a2 2 0 0 1-2 2z",
            "M14 2v5a1 1 0 0 0 1 1h5",
            "M12 12v6",
            "m15 15-3-3-3 3"
        )
    }

    val FileWarning: ImageVector by lazy {
        icon(
            "FileWarning",
            "M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 8v12a2 2 0 0 1-2 2z",
            "M14 2v5a1 1 0 0 0 1 1h5",
            "M12 11v4",
            "M12 18h.01"
        )
    }

    val FileText: ImageVector by lazy {
        icon(
            "FileText",
            "M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 8v12a2 2 0 0 1-2 2z",
            "M14 2v5a1 1 0 0 0 1 1h5",
            "M10 9H8",
            "M16 13H8",
            "M16 17H8"
        )
    }

    val TriangleAlert: ImageVector by lazy {
        icon(
            "TriangleAlert",
            "m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3",
            "M12 9v4",
            "M12 17h.01"
        )
    }

    private fun icon(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            paths.forEach { d ->
                addPath(
                    pathData = addPathNodes(d),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                )
            }
        }.build()
}