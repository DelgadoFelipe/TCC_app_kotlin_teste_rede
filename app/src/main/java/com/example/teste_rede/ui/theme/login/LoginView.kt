package com.example.teste_rede.ui.theme.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.MaterialTheme
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun LoginView(navController: NavController) {
    var email by remember { mutableStateOf("") }
    var pwd by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    fun logon() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                var jsonUser = JSONObject().apply {
                    put("email", email)
                    put("password", pwd)
                }

                var url = URL("https://project.sferra.com.br/api/login")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "Application/json")
                connection.doOutput = true
                connection.outputStream.use { os ->
                    os.write(jsonUser.toString().toByteArray())
                }

                val responseCode = connection.responseCode
                val responseText = connection.inputStream.bufferedReader().use {it.readText()}

                withContext(Dispatchers.Main) {
                    loading = false

                    if (responseCode == 200) {
                        val responseData = JSONObject(responseText)
                        if(responseData.getString("status") == "success") {
                            navController.navigate("successView")
                            println("testeFoi")
                            loading = false
                        }
                        else {
                            println("Erro em logon: ${responseData.getString("status")}")
                        }
                    }
                    else {
                        println("Erro HTTP: ${responseCode}")
                    }
                }
            }
            catch(e: Exception) {
                withContext(Dispatchers.Main) {
                    loading = false
                    println("Erro em logon: ${e.message}")
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = email,
            onValueChange = {email = it},
            label = {Text("Email")},
            placeholder = {Text("Informe seu email")},
            singleLine = true,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = pwd,
            onValueChange = {pwd = it},
            label = {Text("Informe sua senha")},
            singleLine = true,
            enabled = !loading,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (loading) {
            Button(
                onClick = { /*tes*/},
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            }
        }
        else {
            Button(
                onClick = {
                    loading = true
                    logon()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text(
                    text = "Log in",
                    fontSize = 20.sp
                )
            }
        }
    }
}