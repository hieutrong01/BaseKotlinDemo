package com.example.kotlindemo.fragment;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.davemorrissey.labs.subscaleview.ImageSource;
import com.example.kotlindemo.R;
import com.example.kotlindemo.databinding.FragmentPreviewContrractBinding;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link PreviewContrractFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class PreviewContrractFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    
    private FragmentPreviewContrractBinding binding;

    public PreviewContrractFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment PreviewContrractFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static PreviewContrractFragment newInstance(String param1, String param2) {
        PreviewContrractFragment fragment = new PreviewContrractFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentPreviewContrractBinding.inflate(inflater,container,false);
        binding.ivContract.setImage(ImageSource.bitmap(lapPhieuDkttTratruoc()));
        return binding.getRoot();
    }
    public Bitmap lapPhieuDkttTratruoc() {
        try {
            Bitmap bitmap = BitmapFactory.decodeResource(requireContext().getResources(), R.drawable.uiv2_phieu_moi);
            DisplayMetrics metrics = requireContext().getResources().getDisplayMetrics();
            int width = metrics.widthPixels;
            int height = (int) ((float) bitmap.getHeight() / bitmap.getWidth() * width);
            Bitmap drawableBitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);

            Canvas canvas = new Canvas(drawableBitmap);

            Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
            float textSizePx = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 7, // Tăng kích thước text
                    requireContext().getResources().getDisplayMetrics()
            );
            text.setTextSize(textSizePx);
            text.setColor(Color.BLACK);
            text.setTypeface(Typeface.DEFAULT);
            canvas.drawText("Nguyễn Văn A", 290 * (width / 1080f), 213 * (height / 1920f), text);
            canvas.drawText("Nguyễn Văn B", 670 * (width / 1080f), 213 * (height / 1920f), text);

            canvas.drawText("Nguyễn Văn C", 230 * (width / 1080f), 243 * (height / 1920f), text);
            canvas.drawText("0397823682", 660 * (width / 1080f), 243 * (height / 1920f), text);

            canvas.drawText("Hoang Mai, Ha Noi", 180 * (width / 1080f), 275 * (height / 1920f), text);
            canvas.drawText("Số phieu yeu cau", 720 * (width / 1080f), 275 * (height / 1920f), text);


            canvas.drawText("18002020", 180 * (width / 1080f), 307 * (height / 1920f), text);
            canvas.drawText("09", 380 * (width / 1080f), 307 * (height / 1920f), text);
            canvas.drawText("10", 410 * (width / 1080f), 307 * (height / 1920f), text);
            canvas.drawText("2025", 450 * (width / 1080f), 307 * (height / 1920f), text);
            //sua
            canvas.drawText("Hoang Mai, Ha Noi", 640 * (width / 1080f), 307 * (height / 1920f), text);
            canvas.drawText("Hoang Mai, Ha Noi", 140 * (width / 1080f), 340 * (height / 1920f), text);


            canvas.drawText("Hà Nội", 550 * (width / 1080f), 370 * (height / 1920f), text);

            canvas.drawText("27", 675 * (width / 1080f), 370 * (height / 1920f), text);
            canvas.drawText("03", 760 * (width / 1080f), 370 * (height / 1920f), text);
            canvas.drawText("2025", 840 * (width / 1080f), 370 * (height / 1920f), text);
            //
            canvas.drawText("Nguyen Trong Hieu", 150 * (width / 1080f), 525 * (height / 1920f), text);
            canvas.drawText("09", 660 * (width / 1080f), 525 * (height / 1920f), text);
            canvas.drawText("01", 695 * (width / 1080f), 525 * (height / 1920f), text);
            canvas.drawText("2001", 735 * (width / 1080f), 525 * (height / 1920f), text);
            canvas.drawText("Nam", 900 * (width / 1080f), 525 * (height / 1920f), text);

            canvas.drawText("034201002569", 350 * (width / 1080f), 557 * (height / 1920f), text);
            //sua
            canvas.drawText("Cục cảnh sat", 600 * (width / 1080f), 557 * (height / 1920f), text);
            //
            canvas.drawText("21", 925 * (width / 1080f), 557 * (height / 1920f), text);
            canvas.drawText("09", 950 * (width / 1080f), 557 * (height / 1920f), text);
            canvas.drawText("2021", 980 * (width / 1080f), 557 * (height / 1920f), text);
//
           canvas.drawText("thon Hoa Tham, QUan Binh", 245 * (width / 1080f), 587 * (height / 1920f), text);
//            canvas.drawText("Quan Binh", 850 * (width / 1080f), 532 * (height / 1920f), text);
//
//            canvas.drawText("Kien Xuong", 165 * (width / 1080f), 562 * (height / 1920f), text);
//            canvas.drawText("Thai Binh", 520 * (width / 1080f), 562 * (height / 1920f), text);
          canvas.drawText("Viet Nam", 140 * (width / 1080f), 616 * (height / 1920f), text);
//
            canvas.drawText("0397823682", 450 * (width / 1080f), 616 * (height / 1920f), text);
            canvas.drawText("tronghieu@gmail.com", 690 * (width / 1080f), 616 * (height / 1920f), text);
//
            canvas.drawText("lien he khac", 250 * (width / 1080f), 648 * (height / 1920f), text);
//
            canvas.drawText("0812024210", 180 * (width / 1080f), 710 * (height / 1920f), text);
            canvas.drawText("0812024210", 500 * (width / 1080f), 710 * (height / 1920f), text);

//            canvas.drawText("x", 935 * (width / 1080f), 1130 * (height / 1920f), text);
//            canvas.drawText("x", 935 * (width / 1080f), 1198 * (height / 1920f), text);
//            canvas.drawText("x", 935 * (width / 1080f), 1292 * (height / 1920f), text);
//            canvas.drawText("x", 935 * (width / 1080f), 1391 * (height / 1920f), text);
//            canvas.drawText("x", 935 * (width / 1080f), 1455 * (height / 1920f), text);

            canvas.drawText("Hieu", 120 * (width / 1080f), 1750 * (height / 1920f), text);
            canvas.drawText("Nguyen Trong Hieu", 90 * (width / 1080f), 1850 * (height / 1920f), text);



            return drawableBitmap;
        } catch (Exception ex) {
          //  Timber.tag(AppVNPT.TAG).e(ex, "%s lapPhieuDkttTratruoc()", getClass());
        }
        return null;
    }
    
}