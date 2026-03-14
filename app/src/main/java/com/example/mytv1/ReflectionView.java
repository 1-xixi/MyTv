package com.example.mytv1;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;

public class ReflectionView extends FrameLayout {

    private static final float REFLECTION_RATIO = 0.3f; // 倒影高度比例
    private static final float REFLECTION_ALPHA = 0.3f; // 倒影透明度

    public ReflectionView(Context context) {
        super(context);
        init();
    }

    public ReflectionView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ReflectionView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setWillNotDraw(false); // 允许绘制
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // 绘制原始视图
        super.onDraw(canvas);

        // 绘制倒影
        if (getChildCount() > 0) {
            View child = getChildAt(0);
            int width = child.getWidth();
            int height = child.getHeight();
            int reflectionHeight = (int) (height * REFLECTION_RATIO);

            // 创建倒影的缓存
            Bitmap originalBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas originalCanvas = new Canvas(originalBitmap);
            child.draw(originalCanvas);

            // 垂直翻转 bitmap
            Matrix matrix = new Matrix();
            matrix.preScale(1, -1);
            Bitmap reflectionBitmap = Bitmap.createBitmap(
                    originalBitmap, 0, height - reflectionHeight, width, reflectionHeight, matrix, false);

            // 创建渐变效果
            Paint paint = new Paint();
            LinearGradient gradient = new LinearGradient(
                    0, 0, 0, reflectionHeight,
                    0x00000000, 0x88000000,
                    Shader.TileMode.CLAMP);
            paint.setShader(gradient);
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));

            // 绘制倒影
            canvas.drawBitmap(reflectionBitmap, 0, height, null);
            canvas.drawRect(0, height, width, height + reflectionHeight, paint);

            // 释放资源
            originalBitmap.recycle();
            reflectionBitmap.recycle();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        if (getChildCount() > 0) {
            View child = getChildAt(0);
            int childHeight = child.getMeasuredHeight();
            int reflectionHeight = (int) (childHeight * REFLECTION_RATIO);
            int totalHeight = childHeight + reflectionHeight;
            setMeasuredDimension(getMeasuredWidth(), totalHeight);
        }
    }
}