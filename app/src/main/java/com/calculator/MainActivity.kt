package com.calculator

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import org.mozilla.javascript.Context as RhinoContext
import org.mozilla.javascript.Scriptable
@Suppress("DEPRECATION")
class MainActivity : AppCompatActivity() {

    private lateinit var expressionDisplay: TextView
    private lateinit var resultDisplay: TextView

    private var expressionBuilder = StringBuilder()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        expressionDisplay = findViewById(R.id.history)
        resultDisplay = findViewById(R.id.result)
        expressionDisplay.text = ""
        resultDisplay.text = "0"

        setupNumberButtons()
        setupOperatorButtons()
        setupSpecialButtons()
    }

    private fun setupNumberButtons() {
        val numberButtons = listOf(
            R.id.btn_zero, R.id.btn_1, R.id.btn_2, R.id.btn_3,
            R.id.btn_4, R.id.btn_5, R.id.btn_6, R.id.btn_7,
            R.id.btn_8, R.id.btn_9, R.id.btn_dot
        )
        numberButtons.forEach { id ->
            findViewById<Button>(id).setOnClickListener {
                onNumberButtonClick((it as Button).text.toString())
            }
        }
    }

    private fun setupOperatorButtons() {
        val operatorButtons = listOf(
            R.id.btn_plus, R.id.btn_minus, R.id.btn_multiply,
            R.id.btn_divide, R.id.btn_per
        )
        operatorButtons.forEach { id ->
            findViewById<Button>(id).setOnClickListener {
                onOperatorButtonClick((it as Button).text.toString())
            }
        }
        findViewById<Button>(R.id.btn_equal).setOnClickListener {
            onEqualButtonClick()
        }
    }

    private fun setupSpecialButtons() {
        findViewById<Button>(R.id.btn_clear).setOnClickListener {
            onClearButtonClick()
        }
        findViewById<ImageButton>(R.id.backspace).setOnClickListener {
            onBackspaceButtonClick()
        }
    }

    private fun onNumberButtonClick(number: String) {
        expressionBuilder.append(number)
        updateDisplays()
    }

    private fun onOperatorButtonClick(operator: String) {
        if (expressionBuilder.isNotEmpty()) {
            val lastChar = expressionBuilder.last()
            if (lastChar.isDigit() || lastChar == ')') {
                expressionBuilder.append(operator)
                updateDisplays()
            }
        }
    }

    private fun onEqualButtonClick() {
        val finalResult = evaluateExpression()
        if (finalResult.isNotEmpty()) {
            expressionDisplay.text = expressionBuilder.toString()
            resultDisplay.text = finalResult
            expressionBuilder.clear().append(finalResult)
        }
    }

    private fun onClearButtonClick() {
        expressionBuilder.clear()
        expressionDisplay.text = ""
        resultDisplay.text = "0"
    }

    private fun onBackspaceButtonClick() {
        if (expressionBuilder.isNotEmpty()) {
            expressionBuilder.deleteCharAt(expressionBuilder.length - 1)
            updateDisplays()
        } else {
            onClearButtonClick()
        }
    }

    private fun updateDisplays() {
        expressionDisplay.text = expressionBuilder.toString()
        val result = evaluateExpression()
        if (result.isNotEmpty())
            resultDisplay.text = "= $result" else if (expressionBuilder.isEmpty()) {
            resultDisplay.text = "0"
        }
    }

    private fun evaluateExpression(): String {
        return try {

            val rhinoContext: RhinoContext = RhinoContext.enter()
            (-1).also { rhinoContext.optimizationLevel = it }

            val scope: Scriptable = rhinoContext.initStandardObjects()

            val finalExpression = expressionBuilder.toString()
                .replace('×', '*')
                .replace('÷', '/')


            val result = rhinoContext.evaluateString(scope, finalExpression, "JavaScript", 1, null)

            val formattedResult = if (result is Double && result == result.toInt().toDouble()) {
                result.toInt().toString()
            } else {
                result.toString()
            }
            formattedResult

        } catch (e: Exception) {
            ""
        } finally {
            RhinoContext.exit()
        }
    }
}