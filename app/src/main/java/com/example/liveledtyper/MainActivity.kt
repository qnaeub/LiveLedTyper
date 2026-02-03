package com.example.liveledtyper

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvLedDisplay: TextView
    private lateinit var etHiddenInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvLedDisplay = findViewById(R.id.tv_led_display)
        etHiddenInput = findViewById(R.id.et_hidden_input)

        // 1. 키보드 숨김 및 포커스 설정
        etHiddenInput.showSoftInputOnFocus = false
        etHiddenInput.requestFocus()

        // 화면 터치 시 포커스 유지
        etHiddenInput.setOnClickListener {
            etHiddenInput.requestFocus()
        }

        // 2. 타이핑 감지
        etHiddenInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val text = s.toString()

                // 입력된 글자를 그대로 보여줌
                tvLedDisplay.text = text

                // 글자가 없으면 커서(_) 표시 (선택 사항)
                if (text.isEmpty()) {
                    tvLedDisplay.text = "_"
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // 초기화
        tvLedDisplay.text = "READY"
    }
}