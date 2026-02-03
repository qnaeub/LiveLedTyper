package com.example.liveledtyper

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // TextView가 2개로 늘어났습니다.
    private lateinit var tvLine1: TextView
    private lateinit var tvLine2: TextView
    private lateinit var etHiddenInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvLine1 = findViewById(R.id.tv_line_1)
        tvLine2 = findViewById(R.id.tv_line_2)
        etHiddenInput = findViewById(R.id.et_hidden_input)

        etHiddenInput.showSoftInputOnFocus = false
        etHiddenInput.requestFocus()

        etHiddenInput.setOnClickListener { etHiddenInput.requestFocus() }

        etHiddenInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (s == null) return

                val originalText = s.toString()
                var newText = originalText
                var isChanged = false

                // [기능 1] 백틱(`) -> ♡ 변환 (유지)
                if (newText.contains("`")) {
                    newText = newText.replace("`", "♡")
                    isChanged = true
                }

                // [기능 2] 3줄 이상 입력 방지 (유지)
                val linesCheck = newText.split("\n")
                if (linesCheck.size > 2) {
                    newText = linesCheck.take(2).joinToString("\n")
                    isChanged = true
                }

                // 텍스트 변경 반영
                if (isChanged) {
                    etHiddenInput.removeTextChangedListener(this)
                    etHiddenInput.setText(newText)
                    etHiddenInput.setSelection(newText.length)
                    etHiddenInput.addTextChangedListener(this)
                }

                // ★★★ [동적 비율 조정 핵심 로직] ★★★
                val finalLines = newText.split("\n")

                if (finalLines.size == 1) {
                    // 1줄 모드: 화면 전체 사용
                    tvLine1.text = if (finalLines[0].isEmpty()) "_" else finalLines[0]
                    tvLine2.visibility = View.GONE

                    val params1 = tvLine1.layoutParams as android.widget.LinearLayout.LayoutParams
                    params1.weight = 1f
                    tvLine1.layoutParams = params1

                } else {
                    // 2줄 모드
                    tvLine2.visibility = View.VISIBLE

                    val text1 = finalLines[0]
                    val text2 = finalLines[1]

                    tvLine1.text = text1
                    tvLine2.text = text2

                    // [수정됨] 서로의 길이를 반대로 적용합니다!
                    // +4f는 최소한의 높이를 보장하기 위한 안전장치입니다.
                    val len1 = text1.length.toFloat() + 4f
                    val len2 = text2.length.toFloat() + 4f

                    // 윗줄(Line 1)에는 '아랫줄 길이(len2)'만큼의 가중치를 줍니다.
                    // -> 아랫줄이 짧으면(예: "네"), 윗줄은 좁아집니다. (긴 문장은 좁아도 잘 보임)
                    val params1 = tvLine1.layoutParams as android.widget.LinearLayout.LayoutParams
                    params1.weight = len2
                    tvLine1.layoutParams = params1

                    // 아랫줄(Line 2)에는 '윗줄 길이(len1)'만큼의 가중치를 줍니다.
                    // -> 윗줄이 길면, 아랫줄은 아주 넓어집니다. ("네"가 엄청 커짐)
                    val params2 = tvLine2.layoutParams as android.widget.LinearLayout.LayoutParams
                    params2.weight = len1
                    tvLine2.layoutParams = params2
                }
            }
        })
    }
}