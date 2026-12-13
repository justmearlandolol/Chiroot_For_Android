package id.chiroot.android

import android.app.Application

/**
 * Application entry point. No global state is initialized here in this phase;
 * the dependency graph is created in [MainActivity] (and in tests).
 */
class ChirootApplication : Application()
