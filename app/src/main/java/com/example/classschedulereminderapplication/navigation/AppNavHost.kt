package com.example.classschedulereminderapplication.navigation


import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.classschedulereminderapplication.ui.components.BottomNavItem
import com.example.classschedulereminderapplication.ui.screens.auth.ForgotPasswordScreen
import com.example.classschedulereminderapplication.ui.screens.auth.LoginScreen
import com.example.classschedulereminderapplication.ui.screens.auth.SignUpScreen
import com.example.classschedulereminderapplication.ui.screens.classes.AddClassScreen
import com.example.classschedulereminderapplication.ui.screens.classes.ClassDetailsScreen
import com.example.classschedulereminderapplication.ui.screens.classes.EditClassScreen
import com.example.classschedulereminderapplication.ui.screens.home.HomeScreen
import com.example.classschedulereminderapplication.ui.screens.notifications.NotificationsScreen
import com.example.classschedulereminderapplication.ui.screens.profile.EditProfileScreen
import com.example.classschedulereminderapplication.ui.screens.profile.ProfileScreen
import com.example.classschedulereminderapplication.ui.screens.schedule.ScheduleScreen
import com.example.classschedulereminderapplication.ui.screens.settings.ChangePasswordScreen
import com.example.classschedulereminderapplication.ui.screens.settings.LanguageScreen
import com.example.classschedulereminderapplication.ui.screens.settings.ReminderSettingsScreen
import com.example.classschedulereminderapplication.ui.screens.settings.SettingsScreen
import com.example.classschedulereminderapplication.ui.screens.settings.ThemeScreen
import com.example.classschedulereminderapplication.ui.screens.welcome.WelcomeScreen

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
    const val FORGOT_PASSWORD = "forgot_password"
    const val HOME = "home"
    const val SCHEDULE = "schedule"
    const val SETTINGS = "settings"
    const val NOTIFICATIONS = "notifications"
    const val REMINDER_SETTINGS = "reminder_settings"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val CHANGE_PASSWORD = "change_password"
    const val THEME = "theme"
    const val LANGUAGE = "language"
    const val HELP = "help"
    const val ABOUT = "about"
    const val ADD_CLASS = "add_class"
    const val IMPORT_SCHEDULE = "import_schedule"

    // These two carry the id of the class
    const val CLASS_DETAILS = "class_details/{classId}"
    const val EDIT_CLASS = "edit_class/{classId}"
    fun classDetails(id: Int) = "class_details/$id"
    fun editClass(id: Int) = "edit_class/$id"
}

/** Switches between Home / Schedule / Settings from the bottom bar. */
private fun NavHostController.navigateToTab(item: BottomNavItem) {
    val route = when (item) {
        BottomNavItem.Home -> Routes.HOME
        BottomNavItem.Schedule -> Routes.SCHEDULE
        BottomNavItem.Settings -> Routes.SETTINGS
    }
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = if (com.example.classschedulereminderapplication.data.AuthRepository.currentUserEmail.isNotEmpty()) Routes.HOME else Routes.WELCOME) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onLogInClick = { navController.navigate(Routes.LOGIN) },
                onSignUpClick = { navController.navigate(Routes.SIGN_UP) }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onBackClick = { navController.popBackStack() },
                onLoginSuccess = {
                    // Go to Home and remove Welcome/Login from the back stack
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
                onForgotPasswordClick = { navController.navigate(Routes.FORGOT_PASSWORD) },
                onSignUpClick = {
                    // Swap Login for Sign Up so "back" returns to Welcome
                    navController.navigate(Routes.SIGN_UP) { popUpTo(Routes.WELCOME) }
                }
            )
        }
        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onBackClick = { navController.popBackStack() },
                onSignUpSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
                onLogInClick = {
                    navController.navigate(Routes.LOGIN) { popUpTo(Routes.WELCOME) }
                }
            )
        }
        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onBackClick = { navController.popBackStack() },
                onBackToLoginClick = { navController.popBackStack() }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                onProfileClick = { navController.navigate(Routes.PROFILE) },
                onViewScheduleClick = { navController.navigateToTab(BottomNavItem.Schedule) },
                onAddClassClick = { navController.navigate(Routes.ADD_CLASS) },
                onImportClick = { navController.navigate(Routes.IMPORT_SCHEDULE) },
                onClassClick = { navController.navigate(Routes.classDetails(it.id)) },
                onNavItemClick = { navController.navigateToTab(it) }
            )
        }
        composable(Routes.SCHEDULE) {
            ScheduleScreen(
                onAddClassClick = { navController.navigate(Routes.ADD_CLASS) },
                onClassClick = { navController.navigate(Routes.classDetails(it.id)) },
                onNavItemClick = { navController.navigateToTab(it) }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onProfileClick = { navController.navigate(Routes.PROFILE) },
                onChangePasswordClick = { navController.navigate(Routes.CHANGE_PASSWORD) },
                onReminderSettingsClick = { navController.navigate(Routes.REMINDER_SETTINGS) },
                onThemeClick = { navController.navigate(Routes.THEME) },
                onLanguageClick = { navController.navigate(Routes.LANGUAGE) },
                onHelpClick = { navController.navigate(Routes.HELP) },
                onAboutClick = { navController.navigate(Routes.ABOUT) },
                onLoggedOut = {
                    // Clear everything and go back to Welcome
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onNavItemClick = { navController.navigateToTab(it) }
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onBackClick = { navController.popBackStack() },
                onEditClick = { navController.navigate(Routes.EDIT_PROFILE) }
            )
        }
        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen(
                onBackClick = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
        composable(Routes.CHANGE_PASSWORD) {
            ChangePasswordScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Routes.THEME) {
            ThemeScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Routes.LANGUAGE) {
            LanguageScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Routes.REMINDER_SETTINGS) {
            ReminderSettingsScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Routes.ADD_CLASS) {
            AddClassScreen(
                onBackClick = { navController.popBackStack() },
                // After saving, show the Schedule so the new class is visible
                onClassSaved = { navController.popBackStack(Routes.HOME, false); navController.navigateToTab(BottomNavItem.Schedule) },
                onImportClick = { navController.navigate(Routes.IMPORT_SCHEDULE) }
            )
        }
        composable(
            route = Routes.CLASS_DETAILS,
            arguments = listOf(navArgument("classId") { type = NavType.IntType })
        ) { entry ->
            val classId = entry.arguments?.getInt("classId") ?: -1
            ClassDetailsScreen(
                classId = classId,
                onBackClick = { navController.popBackStack() },
                onEditClick = { navController.navigate(Routes.editClass(it.id)) },
                onClassDeleted = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.EDIT_CLASS,
            arguments = listOf(navArgument("classId") { type = NavType.IntType })
        ) { entry ->
            val classId = entry.arguments?.getInt("classId") ?: -1
            EditClassScreen(
                classId = classId,
                onBackClick = { navController.popBackStack() },
                onClassUpdated = { navController.popBackStack() }
            )
        }
        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(
                onBackClick = { navController.popBackStack() },
                onSettingsClick = { navController.navigate(Routes.REMINDER_SETTINGS) }
            )
        }
        // Placeholders until we build these screens (use the phone's back button to return)
        composable(Routes.HELP) { com.example.classschedulereminderapplication.ui.screens.settings.HelpScreen(onBackClick = { navController.popBackStack() }) }
        composable(Routes.ABOUT) { com.example.classschedulereminderapplication.ui.screens.settings.AboutScreen(onBackClick = { navController.popBackStack() }) }
        composable(Routes.IMPORT_SCHEDULE) { com.example.classschedulereminderapplication.ui.screens.classes.ImportScheduleScreen(onBackClick = { navController.popBackStack() }, onAddManuallyClick = { navController.navigate(Routes.ADD_CLASS) { popUpTo(Routes.IMPORT_SCHEDULE) { inclusive = true } } }, onDone = { navController.popBackStack(Routes.HOME, false); navController.navigateToTab(BottomNavItem.Schedule) }) }
    }
}

