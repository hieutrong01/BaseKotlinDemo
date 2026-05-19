package com.example.kotlindemo.base

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LiveData
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.kotlindemo.R
import com.example.kotlindemo.base.binding.BaseBindingFragment
import com.example.kotlindemo.base.eventbus.IEvent
import com.example.kotlindemo.base.eventbus.IEventHandler
import com.example.kotlindemo.base.navigation.IScreenAnim
import com.example.kotlindemo.base.navigation.SlideAnim
import com.example.kotlindemo.utils.ConnectionUtility
import com.example.kotlindemo.utils.KeyboardUtility
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

abstract class AppFragment<DB : ViewDataBinding>(layoutId: Int) :
    BaseBindingFragment<DB>(layoutId), IEventHandler {

    protected val currentActivity by lazy { requireActivity() as AppCompatActivity }

    override fun onEvent(event: IEvent) {
        //
    }

    fun showKeyboard() {
        context?.let { KeyboardUtility.showKeyBoard(it) }
    }

    fun hideKeyboard() {
        activity?.let { KeyboardUtility.hideSoftKeyboard(it) }
    }

    fun <T> observerStateFlow(
        stateFlow: StateFlow<T>,
        lifecycleState: Lifecycle.State = Lifecycle.State.CREATED,
        collect: suspend (T) -> Unit
    ) {
        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(lifecycleState) {
                stateFlow.collect { data ->
                    collect(data)
                }
            }
        }
    }


    protected fun <T> LiveData<T>.observerLiveData(
        onChange: (T) -> Unit
    ) {
        this.observe(this@AppFragment) { data ->
            onChange(data)
        }
    }

    fun showToast(mes: String) {
        Toast.makeText(context, mes, Toast.LENGTH_SHORT).show()
    }

    fun isWifiConnected(): Boolean {
        return context?.let { ConnectionUtility.isWifiConnected(it) } ?: false
    }

    fun isMobileDataConnected(): Boolean {
        return context?.let { ConnectionUtility.isMobileDataConnected(it) } ?: false
    }

    @SuppressLint("MissingPermission")
    fun getNetWorkCarrierName(): String {
        return context?.let { ConnectionUtility.getNetWorkCarrierName(it) } ?: ""
    }

    fun safeReplaceFragment(
        fragment: Fragment,
        containerId: Int = R.id.fragment,
        keepToBackStack: Boolean = true,
        enableAnim: Boolean = true,
        screenAnim: IScreenAnim = SlideAnim()
    ) {
        safeIncludeFragment(
            containerId = containerId,
            fragment = fragment,
            keepToBackStack = keepToBackStack,
            isReplace = true,
            enableAnim = enableAnim,
            screenAnim = screenAnim
        )
    }

    private fun safeIncludeFragment(
        fragment: Fragment,
        containerId: Int,
        isReplace: Boolean,
        keepToBackStack: Boolean,
        enableAnim: Boolean,
        screenAnim: IScreenAnim
    ) {
        try {
            val tag = fragment::class.java.simpleName
            activity?.supportFragmentManager?.beginTransaction()?.apply {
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

    fun popBackStack(
        count: Int? = null, // Số lần pop, null để pop tất cả
        toTag: String? = null, // Pop đến một fragment cụ thể theo tag
        inclusive: Boolean = false // Pop inclusive hay không
    ) {
        activity?.supportFragmentManager?.let { supportFragmentManager ->
            when {
                toTag != null -> {
                    supportFragmentManager.popBackStack(
                        toTag,
                        if (inclusive) FragmentManager.POP_BACK_STACK_INCLUSIVE else 0
                    )
                }

                count != null -> {
                    repeat(count.coerceAtMost(supportFragmentManager.backStackEntryCount)) {
                        supportFragmentManager.popBackStack()
                    }
                }

                else -> {
                    supportFragmentManager.popBackStack(
                        null,
                        if (inclusive) FragmentManager.POP_BACK_STACK_INCLUSIVE else 0
                    )
                }
            }
        }
    }

}