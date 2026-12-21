package net.ubikapps.mediascreensaver.daydream

import android.annotation.SuppressLint
import android.service.dreams.DreamService
import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import net.ubikapps.mediascreensaver.ui.compose.ScreenSaverContent
import net.ubikapps.mediascreensaver.ui.theme.MediaScreenSaverTheme

const val TAG = "MediaScreenSaverService"

class MediaScreenSaverService : DreamService(), LifecycleOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private lateinit var savedStateRegistryController: SavedStateRegistryController
    private var composeView: ComposeView? = null

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController = SavedStateRegistryController.create(this)
        savedStateRegistryController.performRestore(null)
        handleLifecycleEventSafely(Lifecycle.Event.ON_CREATE)
    }

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = true
        isFullscreen = true

        val view = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnLifecycleDestroyed(this@MediaScreenSaverService))
            setViewTreeLifecycleOwner(this@MediaScreenSaverService)
            setViewTreeSavedStateRegistryOwner(this@MediaScreenSaverService)
            setContent {
                MediaScreenSaverTheme(
                    darkTheme = true,
                    hideNavigationBars = true,
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Black,
                    ) { _ ->
                        ScreenSaverContent(
                            onExitScreenSaver = { finish() },
                        )
                    }
                }
            }
        }
        composeView = view
        setContentView(view)
    }

    override fun onDetachedFromWindow() {
        try {
            super.onDetachedFromWindow()
        } catch (e: Throwable) {
            Log.e(TAG, "Error in super.onDetachedFromWindow()", e)
        } finally {
            destroyLifecycleAndDisposeComposition()
        }
    }

    override fun onDestroy() {
        destroyLifecycleAndDisposeComposition()
        try {
            super.onDestroy()
        } catch (e: Throwable) {
            Log.e(TAG, "Error in super.onDestroy()", e)
        }
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        handleLifecycleEventSafely(Lifecycle.Event.ON_RESUME)
    }

    override fun onDreamingStopped() {
        super.onDreamingStopped()
        handleLifecycleEventSafely(Lifecycle.Event.ON_STOP)
    }

    private fun destroyLifecycleAndDisposeComposition() {
        try {
            composeView?.disposeComposition()
        } catch (e: Throwable) {
            Log.e(TAG, "Error disposing composition", e)
        } finally {
            composeView = null
        }
        handleLifecycleEventSafely(Lifecycle.Event.ON_DESTROY)
    }

    private fun handleLifecycleEventSafely(event: Lifecycle.Event) {
        val current = lifecycleRegistry.currentState
        when (event) {
            Lifecycle.Event.ON_CREATE -> {
                if (current == Lifecycle.State.INITIALIZED) {
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
                }
            }
            Lifecycle.Event.ON_START -> {
                if (current == Lifecycle.State.CREATED) {
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
                }
            }
            Lifecycle.Event.ON_RESUME -> {
                if (current == Lifecycle.State.CREATED) {
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
                } else if (current == Lifecycle.State.STARTED) {
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
                }
            }
            Lifecycle.Event.ON_PAUSE -> {
                if (current == Lifecycle.State.RESUMED) {
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
                }
            }
            Lifecycle.Event.ON_STOP -> {
                if (current == Lifecycle.State.RESUMED) {
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
                } else if (current == Lifecycle.State.STARTED) {
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
                }
            }
            Lifecycle.Event.ON_DESTROY -> {
                if (current == Lifecycle.State.RESUMED) {
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
                }
                if (lifecycleRegistry.currentState == Lifecycle.State.STARTED) {
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
                }
                if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
                }
            }
            else -> {}
        }
    }

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry
}