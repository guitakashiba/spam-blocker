package com.spamblocker.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Application entry point. Hilt creates the dependency container here. */
@HiltAndroidApp
class SpamBlockerApp : Application()
