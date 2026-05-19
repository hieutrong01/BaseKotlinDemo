package com.example.kotlindemo.base.common

import android.R
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.annotation.LayoutRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.kotlindemo.base.navigation.FadeAnim
import com.example.kotlindemo.base.navigation.IScreenAnim
import com.example.kotlindemo.base.navigation.SlideAnim

abstract class BaseFragment(@LayoutRes protected val layoutId: Int) : Fragment(), BaseView {
    val TAG = this::class.java.simpleName
    private val baseActivity by lazy { requireActivity() as BaseActivity }
    protected lateinit var myInflater: LayoutInflater
    private lateinit var callback: OnBackPressedCallback
    protected lateinit var viewRoot: View

    init {

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onPrepareInitView()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        if (!::myInflater.isInitialized) {
            myInflater = LayoutInflater.from(requireActivity())
        }
        viewRoot = attachView(inflater, container, savedInstanceState)
        return viewRoot
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)
        if (hasCustomBackPressByFragment()) {
            setBackPressedDispatcher()
        }
        setHasOptionsMenu(isAttachMenuToFragment())
        onInitView()
        onObserverViewModel()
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

    override fun onDestroyView() {
        super.onDestroyView()
        onCleaned()
    }

    override fun onPrepareInitView() {
//        setupStatusBar().let {
//            setStatusColor(it.color, it.isDarkText)
//        }
    }

    override fun onInitView() {
    }

    override fun onCleaned() {
        super.onCleaned()
    }

    open fun isAttachMenuToFragment(): Boolean = true

    open fun hasCustomBackPressByFragment(): Boolean = false

    open fun onBackPressByFragment() {
        baseActivity.onBackPressed()
    }

    open fun getContainerId(): Int = LAYOUT_INVALID

    open fun setupStatusBar(): StatusBar {
        return baseActivity.setupStatusBar()
    }

    open fun attachView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(layoutId, container, false)
    }

    open fun isSoftInputAdjustResize(): Boolean {
        return baseActivity.isSoftInputAdjustResize()
    }

    //region navigate screen

    fun navigateTo(
        clazz: Class<out BaseActivity>,
        bundle: Bundle? = null,
        onCallback: (Intent) -> Unit = {},
    ) {
        baseActivity.navigateTo(clazz = clazz, bundle = bundle, onCallback = onCallback)
    }

    fun navigateBack() {
        activity?.onBackPressed()
    }

    @Deprecated(
        message = "Dừng sử dụng, sử dụng hàm safeReplaceFragment() trong MyVNPTFragment để thay thế tránh cast activity bị crash giữa UIV2 và UIV3",
        level = DeprecationLevel.ERROR
    )
    fun replaceFragment(
        fragment: Fragment,
        bundle: Bundle? = null,
        keepToBackStack: Boolean = true,
        enableAnim: Boolean = true,
        screenAnim: IScreenAnim = SlideAnim()
    ) {
        baseActivity.replaceFragment(fragment, bundle, keepToBackStack, enableAnim, screenAnim)
    }

    @Deprecated(
        message = "Dừng sử dụng, sử dụng hàm safeAddFragment() trong MyVNPTFragment để thay thế tránh cast activity bị crash giữa UIV2 và UIV3",
        level = DeprecationLevel.ERROR
    )
    fun addFragment(
        fragment: Fragment,
        bundle: Bundle? = null,
        keepToBackStack: Boolean = true,
        enableAnim: Boolean = true,
        screenAnim: IScreenAnim = SlideAnim()
    ) {
        baseActivity.addFragment(fragment, bundle, keepToBackStack, enableAnim, screenAnim)
    }



    fun backFragment(tag: String) {
        baseActivity.backFragment(tag)
    }

    fun clearStackFragment() {
        activity?.supportFragmentManager.let { fm ->
            fm?.backStackEntryCount?.let { count ->
                for (i in 0..count) {
                    fm.popBackStack()
                }
            }
        }
    }

    fun getCurrentFragment(): Fragment? {
        return baseActivity.currentFragment()
    }

    fun replaceFragmentInsideFragment(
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

    fun addFragmentInsideFragment(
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
    //endregion

    fun setStatusColor(color: Int = R.color.black, isDarkText: Boolean = true) {
        baseActivity.setStatusColor(color, isDarkText)
    }

    private fun backScreenByFragmentManager(tag: String? = null) {
        if (tag != null) {
            baseActivity.backFragment(tag)
        } else {
            baseActivity.backFragment()
        }
    }

    private fun setBackPressedDispatcher() {
        callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                onBackPressByFragment()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
    }

    //region fragment backstack
    fun includeFragment(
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
            childFragmentManager.beginTransaction().apply {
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
    //endregion
}
