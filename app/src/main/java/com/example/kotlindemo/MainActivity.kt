package com.example.kotlindemo

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kotlindemo.databinding.ActivityMainBinding
import com.example.kotlindemo.fragment.BarChartFragment
import com.example.kotlindemo.fragment.HomeFragment
import com.example.kotlindemo.fragment.PreviewContrractFragment
import androidx.core.content.ContextCompat.startActivity
import com.example.kotlindemo.fragment.datePicker.DatePickerDialogFragment

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import java.util.ArrayList

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var mList: ArrayList<DateItem>
    private var isCheck:Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.recyclerView.setHasFixedSize(true)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        mList = ArrayList()
        prepareData()
        val adapter = MainAdapter(mList,isCheck)
        binding.recyclerView.adapter = adapter

        binding.btnPickerDate.setOnClickListener {
            val datePickerDialog = DatePickerDialogFragment()
            this.supportFragmentManager.beginTransaction().add(R.id.fragment, datePickerDialog)
                .addToBackStack(null)
                .commitAllowingStateLoss()
        }
        binding.btnEkyc.setOnClickListener {
            val intent = Intent(this@MainActivity, LiquidGlassActivity::class.java)
            startActivity(intent)
        }
        binding.btnOn.setOnClickListener {
//            isCheck = true
//            val adapter = MainAdapter(mList, isCheck)
//            binding.recyclerView.adapter = adapter
            val  fragment = PreviewContrractFragment()
            this.supportFragmentManager.beginTransaction().add(R.id.fragment, fragment)
                .addToBackStack(null)
                .commitAllowingStateLoss()
        }
        binding.btnOff.setOnClickListener(View.OnClickListener {
            val  fragment = BarChartFragment()
            this.supportFragmentManager.beginTransaction().add(R.id.fragment, fragment)
                .addToBackStack(null)
                .commitAllowingStateLoss()
        })

        binding.btncheck.setOnClickListener(View.OnClickListener{
            val  fragment = HomeFragment()
            this.supportFragmentManager.beginTransaction().add(R.id.fragment, fragment)
                .addToBackStack(null)
                .commitAllowingStateLoss()
        })

        // Setup BlurView classic API
//        val radius = 20f
//        val decorView = window.decorView
//        val rootView = decorView.findViewById<android.view.ViewGroup>(android.R.id.content)
//        val windowBackground = decorView.background
//
//        // Tạo Outline để cắt viền Blur cho khớp với góc bo 36dp (loại trừ phần shadow ở bottom 4dp)
//        val outlineProvider = object : android.view.ViewOutlineProvider() {
//            override fun getOutline(view: View, outline: android.graphics.Outline) {
//                val bottomMargin = (4 * view.resources.displayMetrics.density).toInt()
//                val radiusPx = 36f * view.resources.displayMetrics.density
//                outline.setRoundRect(0, 0, view.width, view.height - bottomMargin, radiusPx)
//            }
//        }
//
//        binding.blurViewMain.outlineProvider = outlineProvider
//        binding.blurViewMain.clipToOutline = true
//        binding.blurViewMain.setupWith(rootView)
//            .setFrameClearDrawable(windowBackground)
//            .setBlurAlgorithm(eightbitlab.com.blurview.RenderScriptBlur(this))
//            .setBlurRadius(radius)
//
//        binding.blurViewExtra.outlineProvider = outlineProvider
//        binding.blurViewExtra.clipToOutline = true
//        binding.blurViewExtra.setupWith(rootView)
//            .setFrameClearDrawable(windowBackground)
//            .setBlurAlgorithm(eightbitlab.com.blurview.RenderScriptBlur(this))
//            .setBlurRadius(radius)
//
//        // Áp dụng viền Gradient ánh sáng
//        binding.blurViewMain.foreground = createGradientBorder()
//        binding.blurViewExtra.foreground = createGradientBorder()
//
//        setupBottomNavAnimation()
    }

    private fun createGradientBorder(): android.graphics.drawable.Drawable {
        return object : android.graphics.drawable.Drawable() {
            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = 1.5f * resources.displayMetrics.density
            }

            override fun onBoundsChange(bounds: android.graphics.Rect) {
                super.onBoundsChange(bounds)
                // Linear Gradient dọc từ trên xuống dưới (để trên/dưới trắng, trái/phải xám)
                paint.shader = android.graphics.LinearGradient(
                    0f, 0f, 0f, bounds.bottom.toFloat(),
                    intArrayOf(
                        android.graphics.Color.parseColor("#FFFFFFFF"), // Trên cùng trắng
                        android.graphics.Color.parseColor("#1AFFFFFF"), // Giữa xám mờ (cho 2 bên hông)
                        android.graphics.Color.parseColor("#FFFFFFFF")  // Dưới cùng trắng
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
                    android.graphics.Shader.TileMode.CLAMP
                )
            }

            override fun draw(canvas: android.graphics.Canvas) {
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
            @Deprecated("Deprecated in Java", ReplaceWith("android.graphics.PixelFormat.TRANSLUCENT", "android.graphics.PixelFormat"))
            override fun getOpacity(): Int = android.graphics.PixelFormat.TRANSLUCENT
        }
    }

//    private fun setupBottomNavAnimation() {
//        val navItems = listOf(
//            binding.navHome,
//            binding.navServices,
//            binding.navShop,
//            binding.navOffers
//        )
//        val textViews = listOf(
//            binding.textHome,
//            binding.textServices,
//            binding.textShop,
//            binding.textOffers
//        )
//        val imageViews = listOf(
//            binding.iconHome,
//            binding.iconServices,
//            binding.iconShop,
//            binding.iconOffers
//        )
//
//        // Khởi tạo vị trí giọt nước ban đầu và áp dụng hiệu ứng kính lúp
//        binding.navHome.post {
//            val itemWidth = binding.navHome.width
//            val extraWidth = 16f * resources.displayMetrics.density // Đã giảm từ 24dp xuống 16dp
//            val indicatorWidth = itemWidth + extraWidth.toInt()
//
//            val params = binding.waterDropIndicator.layoutParams
//            params.width = indicatorWidth
//            binding.waterDropIndicator.layoutParams = params
//
//            val paddingLeft = (binding.navItemsContainer.parent as View).paddingLeft
//            binding.waterDropIndicator.x = binding.navHome.x + paddingLeft - (extraWidth / 2f)
//
//            applyWaterRefraction(
//                binding.navHome.x + itemWidth / 2f,
//                binding.navItemsContainer.height / 2f,
//                indicatorWidth.toFloat(),
//                0f
//            )
//        }
//
//        binding.navItemsContainer.setOnTouchListener { v, event ->
//            val indicator = binding.waterDropIndicator
//            val itemWidth = v.width / navItems.size
//            val extraWidth = 16f * resources.displayMetrics.density
//            val indicatorWidth = itemWidth + extraWidth.toInt()
//            val paddingLeft = (v.parent as View).paddingLeft
//            val dropCenterY = v.height / 2f
//
//            when (event.action) {
//                android.view.MotionEvent.ACTION_DOWN -> {
//                    // Thiết lập tâm giãn nở ở giữa để taskbar phình đều
//                    binding.mainNavWrapper.pivotX = binding.mainNavWrapper.width / 2f
//                    binding.mainNavWrapper.pivotY = binding.mainNavWrapper.height / 2f
//
//                    // Phình to toàn bộ thanh Taskbar (giảm độ phình xuống 1.03x)
//                    binding.mainNavWrapper.animate()
//                        .scaleX(1.03f)
//                        .scaleY(1.03f)
//                        .setDuration(250) // Chậm lại
//                        .setInterpolator(OvershootInterpolator(2f))
//                        .start()
//
//                    // Phình to giọt nước bên trong (Giảm từ 1.65x xuống 1.25x)
//                    indicator.animate()
//                        .scaleX(1.25f)
//                        .scaleY(1.25f)
//                        .setDuration(250) // Chậm lại
//                        .setInterpolator(OvershootInterpolator(2f))
//                        .start()
//
//                    // Nhảy tới vị trí ngón tay và tăng dần độ biến dạng
//                    val targetX = event.x + paddingLeft - (indicatorWidth / 2f)
//                    indicator.animate().x(targetX).setDuration(100).setUpdateListener {
//                        // Tăng dần intensity từ 0 lên 1 và tự động mở rộng vùng khúc xạ theo tỷ lệ phình
//                        applyWaterRefraction(indicator.x - paddingLeft + indicatorWidth / 2f, dropCenterY, indicatorWidth.toFloat(), 1f)
//                    }.start()
//                }
//                android.view.MotionEvent.ACTION_MOVE -> {
//                    // Trượt theo ngón tay
//                    val targetX = event.x + paddingLeft - (indicatorWidth / 2f)
//                    val clampedX = targetX.coerceIn(paddingLeft - extraWidth / 2f, v.width + paddingLeft - indicatorWidth + extraWidth / 2f)
//                    indicator.x = clampedX
//
//                    // Tính toán làm biến dạng khi giọt nước đi qua (Mở rộng vùng khúc xạ theo tỷ lệ phình)
//                    applyWaterRefraction(clampedX - paddingLeft + indicatorWidth / 2f, dropCenterY, indicatorWidth.toFloat(), 1f)
//
//                    // Cập nhật màu sắc icon tuỳ theo vị trí ngón tay lướt qua
//                    val hoverIndex = (event.x / itemWidth).toInt().coerceIn(0, navItems.size - 1)
//                    for (i in navItems.indices) {
//                        if (i == hoverIndex) {
//                            textViews[i].setTextColor(android.graphics.Color.parseColor("#FFFFFF"))
//                            imageViews[i].setColorFilter(android.graphics.Color.parseColor("#FFFFFF"))
//                        } else {
//                            textViews[i].setTextColor(android.graphics.Color.parseColor("#333333"))
//                            imageViews[i].setColorFilter(android.graphics.Color.parseColor("#333333"))
//                        }
//                    }
//                }
//                android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
//                    // Thu lại toàn bộ thanh Taskbar
//                    binding.mainNavWrapper.animate()
//                        .scaleX(1f)
//                        .scaleY(1f)
//                        .setDuration(350) // Chậm lại
//                        .setInterpolator(android.view.animation.BounceInterpolator())
//                        .start()
//
//                    // Thu lại hình dáng giọt nước
//                    indicator.animate()
//                        .scaleX(1f)
//                        .scaleY(1f)
//                        .setDuration(300) // Chậm lại
//                        .setInterpolator(android.view.animation.BounceInterpolator())
//                        .start()
//
//                    // Hút về nút gần nhất (Snap) và căn giữa giọt nước vào nút
//                    val dropIndex = (event.x / itemWidth).toInt().coerceIn(0, navItems.size - 1)
//                    val targetView = navItems[dropIndex]
//
//                    // Rung rinh khi trượt vào khớp (Jiggle) chậm lại
//                    val jiggleX = ObjectAnimator.ofFloat(indicator, "scaleX", 1f, 1.25f, 0.9f, 1f)
//                    val jiggleY = ObjectAnimator.ofFloat(indicator, "scaleY", 1f, 0.85f, 1.15f, 1f)
//
//                    val targetX = targetView.x + paddingLeft + (itemWidth / 2f) - (indicatorWidth / 2f)
//                    val animX = ObjectAnimator.ofFloat(indicator, "x", targetX)
//
//                    // Giảm dần độ biến dạng (intensity) về 0 khi thả tay ra, đồng thời đồng bộ vùng khúc xạ với tỷ lệ Jiggle
//                    val intensityAnim = android.animation.ValueAnimator.ofFloat(1f, 0f)
//                    intensityAnim.addUpdateListener { anim ->
//                        val currentIntensity = anim.animatedValue as Float
//                        applyWaterRefraction(indicator.x - paddingLeft + indicatorWidth / 2f, dropCenterY, indicatorWidth.toFloat(), currentIntensity)
//                    }
//
//                    val animatorSet = AnimatorSet()
//                    animatorSet.playTogether(animX, jiggleX, jiggleY, intensityAnim)
//                    animatorSet.duration = 350 // Kéo dài thời gian jiggle để nó mượt hơn
//                    animatorSet.interpolator = OvershootInterpolator(1.2f) // Giảm độ nảy quá trớn
//                    animatorSet.start()
//
//                    // Xác nhận màu sắc cho nút được chọn
//                    for (i in navItems.indices) {
//                        if (i == dropIndex) {
//                            textViews[i].setTextColor(android.graphics.Color.parseColor("#FFFFFF"))
//                            imageViews[i].setColorFilter(android.graphics.Color.parseColor("#FFFFFF"))
//                        } else {
//                            textViews[i].setTextColor(android.graphics.Color.parseColor("#333333"))
//                            imageViews[i].setColorFilter(android.graphics.Color.parseColor("#333333"))
//                        }
//                    }
//
//                    // Kích hoạt sự kiện của fragment
//                    if (event.action == android.view.MotionEvent.ACTION_UP) {
//                        targetView.performClick()
//                    }
//                }
//            }
//            true
//        }
//    }
//
//    private var runtimeShader: Any? = null
//
//    @androidx.annotation.RequiresApi(android.os.Build.VERSION_CODES.TIRAMISU)
//    private fun initShader() {
//        val shaderCode = """
//            uniform shader composable;
//            uniform float2 dropCenter;
//            uniform float2 dropHalfSize;
//            uniform float cornerRadius;
//            uniform float intensity;
//
//            float sdRoundRect(float2 p, float2 b, float r) {
//                float2 d = abs(p) - b + float2(r, r);
//                return min(max(d.x, d.y), 0.0) + length(max(d, float2(0.0, 0.0))) - r;
//            }
//
//            half4 main(float2 fragCoord) {
//                float2 p = fragCoord - dropCenter;
//                float d = sdRoundRect(p, dropHalfSize, cornerRadius);
//
//                if (d < 0.0) {
//                    float maxDepth = -dropHalfSize.y;
//                    float r = 1.0 - (d / maxDepth);
//                    r = clamp(r, 0.0, 1.0);
//
//                    float strength = pow(r, 2.5);
//
//                    float2 eps = float2(0.1, 0.0);
//                    float dx = sdRoundRect(p + eps.xy, dropHalfSize, cornerRadius) - d;
//                    float dy = sdRoundRect(p + eps.yx, dropHalfSize, cornerRadius) - d;
//                    float2 dir = normalize(float2(dx, dy) + float2(0.0001, 0.0001));
//
//                    float2 uv = fragCoord - dir * (strength * 35.0 * intensity);
//
//                    float wobble = sin(r * 15.0) * 1.5 * r * intensity;
//                    uv += dir * wobble;
//
//                    return composable.eval(uv);
//                }
//                return composable.eval(fragCoord);
//            }
//        """.trimIndent()
//        runtimeShader = android.graphics.RuntimeShader(shaderCode)
//    }
//
//    private fun applyWaterRefraction(centerX: Float, centerY: Float, indicatorWidth: Float, intensity: Float) {
//        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
//            if (intensity <= 0.01f) {
//                binding.navItemsContainer.setRenderEffect(null)
//                return
//            }
//
//            if (runtimeShader == null) initShader()
//            val shader = runtimeShader as android.graphics.RuntimeShader
//            shader.setFloatUniform("dropCenter", centerX, centerY)
//
//            val currentScaleX = binding.waterDropIndicator.scaleX
//            val currentScaleY = binding.waterDropIndicator.scaleY
//
//            val halfWidth = (indicatorWidth / 2f) * currentScaleX
//            val halfHeight = (binding.waterDropIndicator.height / 2f) * currentScaleY
//
//            shader.setFloatUniform("dropHalfSize", halfWidth, halfHeight)
//            shader.setFloatUniform("cornerRadius", halfHeight)
//            shader.setFloatUniform("intensity", intensity)
//
//            binding.navItemsContainer.setRenderEffect(
//                android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "composable")
//            )
//        }
//    }

    private fun prepareData() {
        mList.add(
            DateItem(
                "Captain America : The First Avenger",
                "During World War II, Steve Rogers decides to volunteer in an experiment that transforms his weak body. He must now battle a secret Nazi organisation headed by Johann Schmidt to defend his nation.",
                R.drawable.captain,
                null,
                1
            )
        )
        mList.add(
            DateItem(
                "Captain America : The First Avenger",
                null,
                null,
                R.drawable.captain,
                0
            )
        )
        mList.add(
            DateItem(
                "Captain America : The First Avenger",
                "During World War II, Steve Rogers decides to volunteer in an experiment that transforms his weak body. He must now battle a secret Nazi organisation headed by Johann Schmidt to defend his nation.",
                R.drawable.captain,
                null,
                1
            )
        )
        mList.add(
            DateItem(
                "Captain America : The First Avenger",
                null,
                null,
                R.drawable.captain,
                0
            )
        )
        mList.add(
            DateItem(
                "Captain America : The First Avenger",
                "During World War II, Steve Rogers decides to volunteer in an experiment that transforms his weak body. He must now battle a secret Nazi organisation headed by Johann Schmidt to defend his nation.",
                R.drawable.captain,
                null,
                1
            )
        )

    }
}