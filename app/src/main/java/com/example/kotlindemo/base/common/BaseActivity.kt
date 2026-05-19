package com.example.kotlindemo.base.common

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Resources
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.InflateException
import android.view.View
import android.view.WindowInsets
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.ColorRes
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.kotlindemo.R
import com.example.kotlindemo.base.navigation.FadeAnim
import com.example.kotlindemo.base.navigation.IScreenAnim


abstract class BaseActivity(
    @LayoutRes protected val layoutId: Int
) : AppCompatActivity(), BaseView{

    val TAG = this::class.java.simpleName
    private var permissionListener: IPermissionListener? = null
    private val launcher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            val listDenied = mutableListOf<String>()
            val listNeverAskAgain = mutableListOf<String>()
            it.forEach { (k, v) ->
                if (!v) {
                    if (shouldShowRequestPermissionRationale(k)) {
                        listDenied.add(k)
                    } else {
                        listNeverAskAgain.add(k)
                    }
                }
            }
            if (listDenied.isEmpty() && listNeverAskAgain.isEmpty()) {
                permissionListener?.onAllow()
            } else {
                permissionListener?.onDenied(listNeverAskAgain)
            }
        }

    init {

    }

    /**
     *
     * LIFECYCLE - VIEW =========================================================================
     *
     */

    override fun onCreate(savedInstanceState: Bundle?) {
        onPrepareInitView()
        super.onCreate(savedInstanceState)
        try {
            orientationScreen()
            if (isFixSingleTask()) {
                if (!isTaskRoot) {
                    finish()
                    return
                }
            }
            attachView()
            onInitView()
            onObserverViewModel()
        } catch (e: InflateException) {
            e.printStackTrace()
            Log.e(TAG, "${e.message}")
        } catch (e: Resources.NotFoundException) {
            e.printStackTrace()
            Log.e(TAG, "${e.message}")
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "${e.message}")
        }
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onStop() {
        super.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onRestart() {
        super.onRestart()
    }

    override fun onInitView() {
//        setupStatusBar().let {
//            setStatusColor(it.color, it.isDarkText)
//        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

    /**
     * task root
     */
    open fun isFixSingleTask(): Boolean = false

    /**
     * xoay màn hình
     */
    open fun isOnlyPortraitScreen(): Boolean = false

    /**
     * frame chứa inflate fragment
     */
    open fun getContainerId(): Int = LAYOUT_INVALID

    /**
     * input adjust resize
     */
    open fun isSoftInputAdjustResize(): Boolean = false

    /**
     * cài đặt status bar
     */
    open fun setupStatusBar(): StatusBar = StatusBar()

    /**
     * cài đặt layout
     */
    open fun attachView() {
        setContentView(layoutId)
    }

    /**
     * điều hướng activity
     */
    fun navigateTo(
        clazz: Class<out BaseActivity>,
        bundle: Bundle? = null,
        onCallback: (Intent) -> Unit = {}
    ) {
        val intent = Intent(this, clazz)
        bundle?.let {
            intent.putExtras(it)
        }
        onCallback.invoke(intent)
        startActivity(intent)
        //animOpenScreen()
    }

    /**
     * trở về activity trước
     */
    open fun navigateBack() {
        onBackPressed()
    }

    /**
     * anim start activity
     */
    open fun animOpenScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(
                OVERRIDE_TRANSITION_OPEN,
                R.anim.slide_enter_right_to_left,
                R.anim.slide_exit_left_to_right
            )
        } else {
            overridePendingTransition(
                R.anim.slide_enter_right_to_left,
                R.anim.slide_exit_left_to_right
            )
        }

    }

    /**
     * anim back activity
     */
    open fun animBackScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(
                OVERRIDE_TRANSITION_CLOSE,
                R.anim.slide_pop_enter_right_to_left,
                R.anim.slide_pop_exit_left_to_right
            )
        } else {
            overridePendingTransition(
                R.anim.slide_pop_enter_right_to_left,
                R.anim.slide_pop_exit_left_to_right
            )
        }

    }

    /**
     * finish activity với animation
     */
    fun finishWithAnimation(hasAnimation: Boolean = true) {
        finish()
        if (hasAnimation) {
            animBackScreen()
        }
    }

    /**
     * replace fragment trong activity
     */
    fun replaceFragment(
        fragment: Fragment,
        bundle: Bundle? = null,
        keepToBackStack: Boolean = true,
        enableAnim: Boolean = false,
        screenAnim: IScreenAnim = FadeAnim()
    ) {
        includeFragment(
            fragment,
            bundle,
            getContainerId(),
            true,
            keepToBackStack,
            enableAnim,
            screenAnim
        )
    }

    /**
     * add fragment trong activity
     */
    fun addFragment(
        fragment: Fragment,
        bundle: Bundle? = null,
        keepToBackStack: Boolean = true,
        enableAnim: Boolean = false,
        screenAnim: IScreenAnim = FadeAnim()
    ) {
        includeFragment(
            fragment,
            bundle,
            getContainerId(),
            false,
            keepToBackStack,
            enableAnim,
            screenAnim
        )
    }

    /**
     * fragment ở trên cùng của backstack trong fragment manager của activity
     */
    fun currentFragment() = supportFragmentManager.fragments.lastOrNull()

    /**
     * xóa fragment trên cùng khỏi backstack trong fragment manager của activity
     */
    fun backFragment(tag: String? = null) {
        if (tag == null) {
            supportFragmentManager.popBackStack()
        } else {
            supportFragmentManager.popBackStack(tag, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }

    }

    /**
     * xóa hết fragment của backstack trong fragment manager của activity
     */
    fun clearStackFragment() {
        supportFragmentManager.let { fm ->
            fm.backStackEntryCount.let { count ->
                for (i in 0..count) {
                    fm.popBackStack()
                }
            }
        }
    }

    /**
     * cài đặt status bar
     * @param color màu background
     * @param isDarkText màu text
     */
    fun setStatusColor(@ColorRes color: Int = R.color.black, isDarkText: Boolean = true) {
        window?.apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                decorView.let {
                    ViewCompat.getWindowInsetsController(it)?.apply {
                        // Light text == dark status bar
                        // máy ảo bị bug có lúc hiển thị sai cái này, trên device thật vẫn sẽ show bt
                        isAppearanceLightStatusBars = isDarkText
                    }
                }
            } else {
                //set text status old api
                decorView.let {
                    it.systemUiVisibility =
                        if (!isDarkText) {
                            it.systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
                        } else {
                            it.systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        }
                }
            }

            //set status color
            statusBarColor = ContextCompat.getColor(this@BaseActivity, color)
        }
    }

    /**
     * xin cấp quyền
     * @param permissions danh sách xin quyền
     * @param listener kết quả xử lý
     */
    fun doRequestPermission(
        permissions: Array<String>,
        listener: IPermissionListener
    ) {
        permissionListener = listener
        launcher.launch(permissions)
    }

    /**
     * cài đặt định hướng màn hình
     */
    open fun orientationScreen() {
        try {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "${e.message}")
        }
    }

    private fun includeFragment(
        fragment: Fragment,
        bundle: Bundle?,
        containerId: Int,
        isReplace: Boolean,
        keepToBackStack: Boolean,
        enableAnim: Boolean,
        screenAnim: IScreenAnim
    ) {
        if (getContainerId() == LAYOUT_INVALID) {
            throw IllegalArgumentException("Cần phải gán container id để replace fragment")
        }
        try {
            val tag = fragment::class.java.simpleName
            bundle?.let {
                fragment.arguments = it
            }
            supportFragmentManager.beginTransaction().apply {
                if (enableAnim) {
                    setCustomAnimations(
                        screenAnim.enter(),
                        screenAnim.exit(),
                        screenAnim.popEnter(),
                        screenAnim.popExit()
                    )
                }
                if (isReplace) {
                    replace(containerId, fragment, tag)
                } else {
                    add(containerId, fragment, tag)
                }
                if (keepToBackStack) {
                    addToBackStack(tag)
                }
                commit()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

@SuppressLint("InternalInsetResource", "DiscouragedApi")
fun Activity.statusBarHeight(): Int {
    val resourceId: Int = resources.getIdentifier("status_bar_height", "dimen", "android")
    if (resourceId > 0) {
        val statusBarHeight: Int = resources.getDimensionPixelSize(resourceId)
        return statusBarHeight
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val windowInsets: WindowInsets = window.decorView.getRootWindowInsets()
        return windowInsets.getInsets(WindowInsets.Type.statusBars()).top
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val windowInsets: WindowInsets = window.decorView.getRootWindowInsets()
        val displayCutout = windowInsets.displayCutout
        if (displayCutout != null) {
            return displayCutout.safeInsetTop
        }
        return 0
    }
    val decorView: View = window.decorView
    val insets = decorView.rootWindowInsets
    if (insets != null) {
        return insets.systemWindowInsetTop
    }
    return 0
}
