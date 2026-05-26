package com.example.kotlindemo.components

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.*
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.animation.BounceInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import androidx.annotation.RequiresApi
import com.example.kotlindemo.base.extension.layoutInflater
import com.example.kotlindemo.databinding.Uiv3BottomNavigationViewBinding
import com.example.kotlindemo.widget.blurview.BlurTarget
import androidx.core.graphics.toColorInt

class Uiv3BottomNavigationView(context: Context, attrs: AttributeSet): FrameLayout(context,attrs) {
    private lateinit var binding: Uiv3BottomNavigationViewBinding
    private var listener: IListener? = null
    private var isBlurSetup = false

    private val navItems by lazy {
        listOf(
            binding.navHome,
            binding.navServices,
            binding.navShop,
            binding.navOffers
        )
    }
    private val textViews by lazy {
        listOf(
            binding.textHome,
            binding.textServices,
            binding.textShop,
            binding.textOffers
        )
    }
    private val imageViews by lazy {
        listOf(
            binding.iconHome,
            binding.iconServices,
            binding.iconShop,
            binding.iconOffers
        )
    }

    init {
        initView()
    }

    enum class BOTTOM_TAB(val value: String) {
        HOME("home"),
        SERVICES("services"),
        SHOP("shop"),
        OFFERS("offers"),
        ;

        companion object {
            fun fromIndex(index: Int): BOTTOM_TAB {
                return values().getOrElse(index) { HOME }
            }
        }
    }

    fun setListener(listener: IListener) {
        this.listener = listener
    }

    interface IListener {
        fun onChangeTab(tab: BOTTOM_TAB)
    }

    private fun findActivity(context: Context): Activity? {
        var ctx = context
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    private fun initView() {
        binding = Uiv3BottomNavigationViewBinding.inflate(layoutInflater, this, true)
        
        val outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                val bottomMargin = (4 * view.resources.displayMetrics.density).toInt()
                val radiusPx = 36f * view.resources.displayMetrics.density
                outline.setRoundRect(0, 0, view.width, view.height - bottomMargin, radiusPx)
            }
        }

        binding.blurViewMain.outlineProvider = outlineProvider
        binding.blurViewMain.clipToOutline = true
        binding.blurViewExtra.outlineProvider = outlineProvider
        binding.blurViewExtra.clipToOutline = true

        binding.blurViewMain.foreground = createGradientBorder()
        binding.blurViewExtra.foreground = createGradientBorder()

        setupBottomNavAnimation()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        post { setupBlur() }
    }

    private fun setupBlur() {
        if (isBlurSetup) return
        
        val blurTarget = findBlurTarget(this) ?: return
        
        var topView: View = this
        var p = this.parent
        while (p is View) {
            topView = p
            p = p.getParent()
        }
        val windowBackground = topView.background ?: blurTarget.background ?: android.graphics.drawable.ColorDrawable(Color.WHITE)
        
        val radius = 25f
        // Reduce opacity so the blurred background text is visible instead of washed out
        val mainOverlayColor = Color.parseColor("#4DFFFFFF") // 30% opacity
        val extraOverlayColor = Color.parseColor("#33FFFFFF") // 20% opacity

        binding.blurViewMain.setupWith(blurTarget, 1f, true)
            .setFrameClearDrawable(windowBackground)
            .setBlurRadius(radius)
            .setOverlayColor(mainOverlayColor)

        binding.blurViewExtra.setupWith(blurTarget, 1f, true)
            .setFrameClearDrawable(windowBackground)
            .setBlurRadius(radius)
            .setOverlayColor(extraOverlayColor)
            
        isBlurSetup = true
    }

    private fun findBlurTarget(view: View): BlurTarget? {
        var current = view.parent as? ViewGroup
        while (current != null) {
            if (current is BlurTarget) return current
            for (i in 0 until current.childCount) {
                val child = current.getChildAt(i)
                if (child is BlurTarget) return child
            }
            current = current.parent as? ViewGroup
        }
        return null
    }

    private fun createGradientBorder(): android.graphics.drawable.Drawable {
        return object : Drawable() {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.5f * resources.displayMetrics.density
            }

            override fun onBoundsChange(bounds: android.graphics.Rect) {
                super.onBoundsChange(bounds)
                val white = android.graphics.Color.parseColor("#FFFFFFFF")
                val gray = android.graphics.Color.parseColor("#80999999") // Translucent gray

                paint.shader = android.graphics.SweepGradient(
                    bounds.exactCenterX(), bounds.exactCenterY(),
                    intArrayOf(
                        gray,  // 0 degrees: Right edge -> Gray
                        white, // 45 degrees: Bottom Right -> White
                        gray,  // 90 degrees: Bottom edge -> Gray
                        gray,  // 135 degrees: Bottom Left -> Gray
                        gray,  // 180 degrees: Left edge -> Gray
                        white, // 225 degrees: Top Left -> White
                        white, // 270 degrees: Top edge -> White
                        white, // 315 degrees: Top Right -> White
                        gray   // 360 degrees: Right edge -> Gray
                    ),
                    null
                )
            }

            override fun draw(canvas: Canvas) {
                val bottomMargin = 4f * resources.displayMetrics.density
                val rect = android.graphics.RectF(
                    bounds.left.toFloat() + paint.strokeWidth / 2,
                    bounds.top.toFloat() + paint.strokeWidth / 2,
                    bounds.right.toFloat() - paint.strokeWidth / 2,
                    bounds.bottom.toFloat() - bottomMargin - paint.strokeWidth / 2
                )
                val cornerRadius = 36f * resources.displayMetrics.density
                canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint)
            }

            override fun setAlpha(alpha: Int) {}
            override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) {}
            @Deprecated("Deprecated in Java", ReplaceWith("PixelFormat.TRANSLUCENT", "android.graphics.PixelFormat"))
            override fun getOpacity(): Int = android.graphics.PixelFormat.TRANSLUCENT
        }
    }

    private fun setupBottomNavAnimation() {
        binding.navHome.post {
            val itemWidth = binding.navHome.width
            val extraWidth = 16f * resources.displayMetrics.density
            val indicatorWidth = itemWidth + extraWidth.toInt()

            val params = binding.waterDropIndicator.layoutParams
            params.width = indicatorWidth
            binding.waterDropIndicator.layoutParams = params

            val paddingLeft = (binding.navItemsContainer.parent as View).paddingLeft
            binding.waterDropIndicator.x = binding.navHome.x + paddingLeft - (extraWidth / 2f)

            applyWaterRefraction(
                binding.navHome.x + itemWidth / 2f,
                binding.navItemsContainer.height / 2f,
                indicatorWidth.toFloat(),
                0f
            )
        }

        binding.navItemsContainer.setOnTouchListener { v, event ->
            val indicator = binding.waterDropIndicator
            val itemWidth = v.width / navItems.size
            val extraWidth = 16f * resources.displayMetrics.density
            val indicatorWidth = itemWidth + extraWidth.toInt()
            val paddingLeft = (v.parent as View).paddingLeft
            val dropCenterY = v.height / 2f

            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    binding.mainNavWrapper.pivotX = binding.mainNavWrapper.width / 2f
                    binding.mainNavWrapper.pivotY = binding.mainNavWrapper.height / 2f

                    binding.mainNavWrapper.animate()
                        .scaleX(1.03f)
                        .scaleY(1.03f)
                        .setDuration(250)
                        .setInterpolator(OvershootInterpolator(2f))
                        .start()

                    indicator.animate()
                        .scaleX(1.25f)
                        .scaleY(1.25f)
                        .setDuration(250)
                        .setInterpolator(OvershootInterpolator(2f))
                        .start()

                    val targetX = event.x + paddingLeft - (indicatorWidth / 2f)
                    indicator.animate().x(targetX).setDuration(100).setUpdateListener {
                        applyWaterRefraction(indicator.x - paddingLeft + indicatorWidth / 2f, dropCenterY, indicatorWidth.toFloat(), 1f)
                    }.start()
                }
                android.view.MotionEvent.ACTION_MOVE -> {
                    val targetX = event.x + paddingLeft - (indicatorWidth / 2f)
                    val clampedX = targetX.coerceIn(paddingLeft - extraWidth / 2f, v.width + paddingLeft - indicatorWidth + extraWidth / 2f)
                    indicator.x = clampedX
                    applyWaterRefraction(clampedX - paddingLeft + indicatorWidth / 2f, dropCenterY, indicatorWidth.toFloat(), 1f)

                    val hoverIndex = (event.x / itemWidth).toInt().coerceIn(0, navItems.size - 1)
                    updateTabUI(hoverIndex)
                }
                android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                    binding.mainNavWrapper.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(350)
                        .setInterpolator(android.view.animation.BounceInterpolator())
                        .start()

                    indicator.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(300)
                        .setInterpolator(android.view.animation.BounceInterpolator())
                        .start()

                    val dropIndex = (event.x / itemWidth).toInt().coerceIn(0, navItems.size - 1)
                    snapToTab(dropIndex)

                    if (event.action == android.view.MotionEvent.ACTION_UP) {
                        listener?.onChangeTab(BOTTOM_TAB.fromIndex(dropIndex))
                    }
                }
            }
            true
        }
    }

    fun setSelectedTab(index: Int) {
        if (index in navItems.indices) {
            snapToTab(index)
        }
    }

    private fun snapToTab(index: Int) {
        val indicator = binding.waterDropIndicator
        val itemWidth = binding.navItemsContainer.width / navItems.size
        val extraWidth = 16f * resources.displayMetrics.density
        val indicatorWidth = itemWidth + extraWidth.toInt()
        val paddingLeft = (binding.navItemsContainer.parent as View).paddingLeft
        val dropCenterY = binding.navItemsContainer.height / 2f
        val targetView = navItems[index]

        val jiggleX = ObjectAnimator.ofFloat(indicator, "scaleX", 1f, 1.25f, 0.9f, 1f)
        val jiggleY = ObjectAnimator.ofFloat(indicator, "scaleY", 1f, 0.85f, 1.15f, 1f)

        val targetX = targetView.x + paddingLeft + (itemWidth / 2f) - (indicatorWidth / 2f)
        val animX = ObjectAnimator.ofFloat(indicator, "x", targetX)

        val intensityAnim = android.animation.ValueAnimator.ofFloat(1f, 0f)
        intensityAnim.addUpdateListener { anim ->
            val currentIntensity = anim.animatedValue as Float
            applyWaterRefraction(indicator.x - paddingLeft + indicatorWidth / 2f, dropCenterY, indicatorWidth.toFloat(), currentIntensity)
        }

        val animatorSet = AnimatorSet()
        animatorSet.playTogether(animX, jiggleX, jiggleY, intensityAnim)
        animatorSet.duration = 350
        animatorSet.interpolator = OvershootInterpolator(1.2f)
        animatorSet.start()

        updateTabUI(index)
    }

    private fun updateTabUI(selectedIndex: Int) {
        for (i in navItems.indices) {
            if (i == selectedIndex) {
                textViews[i].setTextColor(android.graphics.Color.parseColor("#FFFFFF"))
                imageViews[i].setColorFilter(android.graphics.Color.parseColor("#FFFFFF"))
            } else {
                textViews[i].setTextColor(android.graphics.Color.parseColor("#333333"))
                imageViews[i].setColorFilter(android.graphics.Color.parseColor("#333333"))
            }
        }
    }

    private var runtimeShader: Any? = null

    @androidx.annotation.RequiresApi(android.os.Build.VERSION_CODES.TIRAMISU)
    private fun initShader() {
        val shaderCode = """
            uniform shader composable;
            uniform float2 dropCenter;
            uniform float2 dropHalfSize;
            uniform float cornerRadius;
            uniform float intensity;
            
            float sdRoundRect(float2 p, float2 b, float r) {
                float2 d = abs(p) - b + float2(r, r);
                return min(max(d.x, d.y), 0.0) + length(max(d, float2(0.0, 0.0))) - r;
            }
            
            half4 main(float2 fragCoord) {
                float2 p = fragCoord - dropCenter;
                float d = sdRoundRect(p, dropHalfSize, cornerRadius);
                
                if (d < 0.0) {
                    float maxDepth = -dropHalfSize.y; 
                    float r = 1.0 - (d / maxDepth);
                    r = clamp(r, 0.0, 1.0);
                    
                    float strength = pow(r, 2.5); 
                    
                    float2 eps = float2(0.1, 0.0);
                    float dx = sdRoundRect(p + eps.xy, dropHalfSize, cornerRadius) - d;
                    float dy = sdRoundRect(p + eps.yx, dropHalfSize, cornerRadius) - d;
                    float2 dir = normalize(float2(dx, dy) + float2(0.0001, 0.0001));
                    
                    float2 uv = fragCoord - dir * (strength * 35.0 * intensity);
                    
                    float wobble = sin(r * 15.0) * 1.5 * r * intensity;
                    uv += dir * wobble;

                    return composable.eval(uv);
                }
                return composable.eval(fragCoord);
            }
        """.trimIndent()
        runtimeShader = android.graphics.RuntimeShader(shaderCode)
    }

    private fun applyWaterRefraction(centerX: Float, centerY: Float, indicatorWidth: Float, intensity: Float) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (intensity <= 0.01f) {
                binding.navItemsContainer.setRenderEffect(null)
                return
            }

            if (runtimeShader == null) initShader()
            val shader = runtimeShader as android.graphics.RuntimeShader
            shader.setFloatUniform("dropCenter", centerX, centerY)

            val currentScaleX = binding.waterDropIndicator.scaleX
            val currentScaleY = binding.waterDropIndicator.scaleY

            val halfWidth = (indicatorWidth / 2f) * currentScaleX
            val halfHeight = (binding.waterDropIndicator.height / 2f) * currentScaleY

            shader.setFloatUniform("dropHalfSize", halfWidth, halfHeight)
            shader.setFloatUniform("cornerRadius", halfHeight)
            shader.setFloatUniform("intensity", intensity)

            binding.navItemsContainer.setRenderEffect(
                android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "composable")
            )
        }
    }
}
