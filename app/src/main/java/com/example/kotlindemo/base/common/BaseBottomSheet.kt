package com.example.kotlindemo.base.common

import android.app.Dialog
import android.content.DialogInterface
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.example.kotlindemo.R

abstract class BaseBottomSheet(@LayoutRes protected val layoutId: Int) :
    BottomSheetDialogFragment() {
    val TAG = this::class.java.simpleName
    private var listener: IBottomSheetListener? = null

    private val behaviorCallBack = object : BottomSheetBehavior.BottomSheetCallback() {
        override fun onStateChanged(bottomSheet: View, newState: Int) {
            listener?.onStateChanged(bottomSheet, newState)
            if (newState == BottomSheetBehavior.STATE_COLLAPSED &&
                bottomSheetOption().peekHeight == BottomSheetOption.Companion.NO_PEEK
            ) {
                dismissSheet()
            }
        }

        override fun onSlide(bottomSheet: View, slideOffset: Float) {
            listener?.onSlide(bottomSheet, slideOffset)
        }
    }

    private var bottomSheet: BottomSheetDialog? = null

    override fun getTheme(): Int = R.style.BottomSheetDialog

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        bottomSheet = super.onCreateDialog(savedInstanceState) as BottomSheetDialog

        bottomSheet!!.apply {
            behavior.apply {
                isDraggable = bottomSheetOption().enableDrag()
                state = BottomSheetBehavior.STATE_EXPANDED
//                maxHeight = bottomSheetOption().maxHeight
                peekHeight = bottomSheetOption().peekHeight
                addBottomSheetCallback(behaviorCallBack)
            }
            setOnKeyListener { _: DialogInterface?, keyCode: Int, event: KeyEvent ->
                if (keyCode == KeyEvent.KEYCODE_BACK &&
                    event.action == KeyEvent.ACTION_UP
                ) {
                    handlerOnBackPress()
                    return@setOnKeyListener true
                } else {
                    return@setOnKeyListener false
                }
            }
            setCancelable(bottomSheetOption().isCancelable)
            setCanceledOnTouchOutside(bottomSheetOption().enableDismissByTouchOutSide())
            window?.setBackgroundDrawable(ColorDrawable(bottomSheetOption().barrierColor))
        }

        return bottomSheet!!
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        onPrepareInitView()
        return attachView(inflater, container, savedInstanceState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        onInitView()
        onViewCreated(view)
    }

    override fun dismiss() {
        super.dismiss()
        bottomSheet?.behavior?.removeBottomSheetCallback(behaviorCallBack)
    }

    open fun onPrepareInitView() {}

    abstract fun onInitView()
    open fun onViewCreated(view: View) {}

    open fun attachView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(layoutId, container, false)
    }

    open fun bottomSheetOption(): BottomSheetOption = BottomSheetOption()

    fun showSheet(fm: FragmentManager, tag: String = TAG) {
        if (!isAdded) {
            show(fm, tag)
        }
    }

    fun dismissSheet() {
        if (isAdded) {
            dismiss()
        }
    }

    fun setCallback(listener: IBottomSheetListener) {
        this.listener = listener
    }

    private fun handlerOnBackPress() {
        listener?.onHandlerBackPress()
        if (bottomSheetOption().enableDismissByOnBackPressed()) {
            dismissSheet()
        }
    }

    interface IBottomSheetListener {
        fun onStateChanged(bottomSheet: View, newState: Int) {}
        fun onSlide(bottomSheet: View, slideOffset: Float) {}
        fun onHandlerBackPress() {}
    }
}
