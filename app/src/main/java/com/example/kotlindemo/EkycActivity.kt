package com.example.kotlindemo

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.kotlindemo.databinding.ActivityEkycBinding
import com.example.kotlindemo.databinding.ActivityMainBinding
import com.example.kotlindemo.databinding.ContentEkycBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class EkycActivity : AppCompatActivity() {

    // Khai báo biến binding, sau này sẽ được khởi tạo
    private lateinit var binding: ActivityEkycBinding

    // Uri để lưu ảnh giấy tờ
    private var idCardUri: Uri? = null
    // Uri để lưu ảnh khuôn mặt
    private var faceUri: Uri? = null

    // Định dạng ngày giờ cho tên file ảnh
    private val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())

    // Khởi tạo Activity Result Launcher để xử lý việc chụp ảnh giấy tờ
    private val takeIdCardPictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            // Hiển thị ảnh đã chụp lên ImageView thông qua binding
            binding.idCardImageView.setImageURI(idCardUri)
            binding.statusTextView.text = "Giấy tờ đã được chụp thành công!"
            binding.captureIdCardButton.isEnabled = false // Vô hiệu hóa nút sau khi chụp
            binding.captureFaceButton.isEnabled = true // Kích hoạt nút chụp ảnh khuôn mặt
        } else {
            Toast.makeText(this, "Không thể chụp ảnh giấy tờ.", Toast.LENGTH_SHORT).show()
        }
    }

    // Khởi tạo Activity Result Launcher để xử lý việc chụp ảnh khuôn mặt
    private val takeFacePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            // Hiển thị ảnh đã chụp lên ImageView thông qua binding
            binding.faceImageView.setImageURI(faceUri)
            binding.statusTextView.text = "Khuôn mặt đã được chụp thành công!"
            binding.captureFaceButton.isEnabled = false // Vô hiệu hóa nút sau khi chụp

            // TODO: Ở đây, bạn sẽ gửi hai ảnh (idCardUri và faceUri) lên server
            // để xử lý OCR và so khớp khuôn mặt.
            // Ví dụ: callEkycApi(idCardUri, faceUri)
            Toast.makeText(this, "Quá trình xác minh hoàn tất! (demo)", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Không thể chụp ảnh khuôn mặt.", Toast.LENGTH_SHORT).show()
        }
    }

    // Khởi tạo Activity Result Launcher để yêu cầu quyền truy cập camera
    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Nếu quyền được cấp, bắt đầu chụp ảnh
            startCameraForIdCard()
        } else {
            // Nếu quyền bị từ chối, thông báo cho người dùng
            Toast.makeText(this, "Ứng dụng cần quyền truy cập camera để hoạt động.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Khởi tạo binding và liên kết với layout
        binding = ActivityEkycBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Vô hiệu hóa nút chụp ảnh khuôn mặt ban đầu thông qua binding
        binding.captureFaceButton.isEnabled = false

        // Đặt lắng nghe sự kiện click cho nút chụp ảnh giấy tờ thông qua binding
        binding.captureIdCardButton.setOnClickListener {
            // Kiểm tra và yêu cầu quyền truy cập camera
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                startCameraForIdCard()
            } else {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        // Đặt lắng nghe sự kiện click cho nút chụp ảnh khuôn mặt thông qua binding
        binding.captureFaceButton.setOnClickListener {
            startCameraForFace()
        }
    }

    // Hàm chuẩn bị file và khởi động intent camera để chụp giấy tờ
    private fun startCameraForIdCard() {
        // Tạo một tệp ảnh tạm thời
        val photoFile = File(externalCacheDir, "id_card_photo_${timeStamp}.jpg")
        idCardUri = FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            photoFile
        )
        // Gọi Activity Result Launcher để khởi động camera
        takeIdCardPictureLauncher.launch(idCardUri)
    }

    // Hàm chuẩn bị file và khởi động intent camera để chụp khuôn mặt
    private fun startCameraForFace() {
        // Tạo một tệp ảnh tạm thời
        val photoFile = File(externalCacheDir, "face_photo_${timeStamp}.jpg")
        faceUri = FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            photoFile
        )
        // Gọi Activity Result Launcher để khởi động camera
        takeFacePictureLauncher.launch(faceUri)
    }
}
