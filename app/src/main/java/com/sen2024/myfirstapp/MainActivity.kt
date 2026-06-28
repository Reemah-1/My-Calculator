package com.sen2024.myfirstapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sen2024.myfirstapp.ui.theme.MyFirstAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyFirstAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorApp(modifier: Modifier = Modifier, viewModel: CalculatorViewModel = viewModel()) {
    if (viewModel.isMatrixMode) {
        MatrixScreen(modifier, viewModel)
    } else {
        StandardCalculatorScreen(modifier, viewModel)
    }
}

@Composable
fun StandardCalculatorScreen(modifier: Modifier = Modifier, viewModel: CalculatorViewModel) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Scientific", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Button(onClick = { viewModel.toggleMatrixMode() }) {
                Text("Matrix Mode")
            }
        }
        
        Text(
            text = viewModel.display,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
            maxLines = 2
        )

        val buttons = listOf(
            "C", "(", ")", "/",
            "7", "8", "9", "*",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "0", ".", "^", "=",
            "sin", "cos", "tan", "sqrt",
            "sinh", "cosh", "tanh", "!",
            "log", "ln", "nCr", "nPr"
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(buttons) { button ->
                CalculatorButton(button) {
                    when (button) {
                        "C" -> viewModel.onClearClick()
                        "=" -> viewModel.onEqualClick()
                        in listOf("+", "-", "*", "/", "^", "nCr", "nPr") -> viewModel.onOperationClick(button)
                        in listOf("sin", "cos", "tan", "sinh", "cosh", "tanh", "log", "ln", "sqrt", "!") -> viewModel.onScientificOperation(button)
                        else -> viewModel.onDigitClick(button)
                    }
                }
            }
        }
    }
}

@Composable
fun MatrixScreen(modifier: Modifier = Modifier, viewModel: CalculatorViewModel) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Matrix Mode (2x2)", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Button(onClick = { viewModel.toggleMatrixMode() }) {
                Text("Standard Mode")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Matrix A")
        MatrixInput(viewModel.matrixA.value)

        Spacer(modifier = Modifier.height(16.dp))

        Text("Matrix B")
        MatrixInput(viewModel.matrixB.value)

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { viewModel.calculateMatrixAdd() }) { Text("A + B") }
            Button(onClick = { viewModel.calculateMatrixMult() }) { Text("A * B") }
        }

        Spacer(modifier = Modifier.height(16.dp))

        viewModel.matrixResult?.let { result ->
            Text("Result")
            MatrixDisplay(result)
        }
    }
}

@Composable
fun MatrixInput(matrix: Array<DoubleArray>) {
    Column {
        for (i in 0..1) {
            Row {
                for (j in 0..1) {
                    var text by remember { mutableStateOf(matrix[i][j].toString()) }
                    OutlinedTextField(
                        value = text,
                        onValueChange = {
                            text = it
                            it.toDoubleOrNull()?.let { valDouble -> matrix[i][j] = valDouble }
                        },
                        modifier = Modifier.width(80.dp).padding(4.dp),
                        singleLine = true
                    )
                }
            }
        }
    }
}

@Composable
fun MatrixDisplay(matrix: Array<DoubleArray>) {
    Column {
        for (i in 0..1) {
            Row {
                for (j in 0..1) {
                    Text(
                        text = matrix[i][j].toString(),
                        modifier = Modifier.width(80.dp).padding(8.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(symbol: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .aspectRatio(1.2f)
            .fillMaxSize(),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                symbol == "=" -> MaterialTheme.colorScheme.primary
                symbol in listOf("C", "/", "*", "-", "+", "^") -> MaterialTheme.colorScheme.secondary
                symbol.length > 1 -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        contentPadding = PaddingValues(2.dp)
    ) {
        Text(text = symbol, fontSize = if (symbol.length > 3) 10.sp else 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorPreview() {
    MyFirstAppTheme {
        CalculatorApp()
    }
}

@Preview(showBackground = true)
@Composable
fun MatrixModePreview() {
    MyFirstAppTheme {
        val viewModel = CalculatorViewModel()
        viewModel.isMatrixMode = true
        CalculatorApp(viewModel = viewModel)
    }
}
