package com.example.yemekhane.ui.common

import android.content.Context
import android.graphics.Rect
import android.text.method.TransformationMethod
import android.util.AttributeSet
import android.view.View
import androidx.appcompat.widget.AppCompatTextView
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.uiLocale

/**
 * Text.Overline başlıkları. android:textAllCaps cihaz dilini kullanır ve Türkçe olmayan
 * telefonlarda "Bakiyeniz"i "BAKIYENIZ" yapar; burada her zaman tr-TR kuralı (i → İ) uygulanır.
 * Asıl metin değişmez, ekran okuyucu onu okur.
 */
internal class OverlineTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.textViewStyle
) : AppCompatTextView(context, attrs, defStyleAttr) {

    init {
        transformationMethod = TurkishCaps
    }

    private object TurkishCaps : TransformationMethod {
        override fun getTransformation(source: CharSequence?, view: View?): CharSequence? =
            source?.toString()?.uppercase(view?.context?.uiLocale ?: Campus.locale)

        override fun onFocusChanged(
            view: View?, sourceText: CharSequence?, focused: Boolean, direction: Int, previouslyFocusedRect: Rect?
        ) = Unit
    }
}
