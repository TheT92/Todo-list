package com.tian.assignment1

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.graphics.Paint.Align
import android.icu.util.Calendar
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class TodoItemActivity: ComponentActivity() {
    private lateinit var dbh: DBHelper
    private lateinit var sdb: SQLiteDatabase
    private  var listId: Int = -1
    private var id: Int = -1
    private val color = Color(0xFF1890FF)
    var inputName = mutableStateOf("")
    var dueDate = mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        listId = intent.getIntExtra("listId", -1)
        id = intent.getIntExtra("id", -1)
        if(id > -1) {
            inputName.value = intent.getStringExtra("name").toString()
            dueDate.value = intent.getStringExtra("dueDate").toString()
        }
        setContent {
            RenderForm()
        }
        dbh = DBHelper(this, "test.db", null, 1)
        sdb = dbh.writableDatabase
    }

    @Composable
    private fun RenderForm() {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 20.dp)
        ) {
            Column (
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if(id > -1) "Edit Todo Item" else "Add Todo Item",
                    fontSize = 30.sp,
                    modifier = Modifier.padding(bottom = 10.dp, top = 10.dp)
                )
                Text(
                    text = "Name",
                    fontSize = 20.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                TextField(
                    value = inputName.value,
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedPlaceholderColor = Color.Gray,
                        focusedPlaceholderColor = Color.Gray,
                    ),
                    maxLines = 1,
                    placeholder = { Text("Enter item name") },
                    modifier = Modifier.background(Color.White).padding(bottom = 20.dp).fillMaxWidth().height(60.dp),
                    onValueChange = {inputName.value = it},

                )
                Text(
                    text = "Due Date",
                    fontSize = 20.sp,
                )
                TextButton(
                    shape = RectangleShape,
                    modifier = Modifier.background(Color.Transparent).fillMaxWidth().height(60.dp),
                    onClick = {chooseDate()}
                ) {
                    Text(
                        text= if(!dueDate.value.isEmpty()) dueDate.value else "Please choose a date",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Left,
                        color = Color.Gray,
                        fontSize = 16.sp
                    )
                }
                HorizontalDivider(color = Color.Black)
            }
            Button(
                shape = RectangleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = color
                ),
                onClick = {onSubmit()},
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Text(text = "Submit", fontSize = 20.sp)
            }
        }
    }

    private fun chooseDate() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog (
            this,
            { view, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = "$selectedYear-${if((selectedMonth + 1) < 10) "0${selectedMonth + 1}" else selectedMonth + 1}-${if(selectedDay < 10) "0$selectedDay" else selectedDay}"
                println("Selected Date: $selectedDate")
                dueDate.value = selectedDate
            },
            year, month, day
        )
        datePickerDialog.show()
    }

    private fun onSubmit() {
        var builder = AlertDialog.Builder(this).setTitle("Notification")
        if(inputName.value.isEmpty() || inputName.value.isNullOrEmpty() || inputName.value.isBlank()) {
            return builder.setMessage("Please Enter Item Name").create().show()
        }
        if(inputName.value.length > 20) {
            return builder.setMessage("No More Than 20 Characters").create().show()
        }

        val row: ContentValues = ContentValues().apply{
            put("NAME", inputName.value)
            put("LIST_ID", listId)
            put("DUE_DATE", dueDate.value.toString())
            put("STATE", 0)
        }
        try {
            if(id > -1) {
                sdb.update("todo_item", row, "id = ?", arrayOf(id.toString()))
                builder.setMessage("Update Success!")
            } else {
                sdb.insert("todo_item", null, row)
                builder.setMessage("Add Success!")
            }
            val dia = builder.create()
            dia.show()
            finish()
        } catch (e: Exception) {
            builder.setMessage("Add Failed, please try later!")
            val dia = builder.create()
            dia.show()
        }

    }
}