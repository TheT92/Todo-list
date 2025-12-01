package com.tian.assignment1

import android.app.AlertDialog
import android.content.ContentValues
import android.content.Intent
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@ExperimentalFoundationApi
@ExperimentalMaterial3Api
class MainActivity : ComponentActivity() {
    private data class ListEntity (
        val id: Int,
        val name: String,
        val latestDueDate: String,
        val hasToday: Int,
        val hasExpired: Int
    )

    private lateinit var dbh: DBHelper
    private lateinit var sdb: SQLiteDatabase

    private var inputName = mutableStateOf("")
    private var listId: Int = -1
    private val color = Color(0xFF1890FF)
    private var todoList = mutableStateListOf<ListEntity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RenderContent(onItemClick = { item -> onListItemClick(item) })
        }
        dbh = DBHelper(this, "test.db", null, 1)
        sdb = dbh.writableDatabase
    }

    override fun onResume() {
        super.onResume()
        retrieveData()
    }

    @ExperimentalFoundationApi
    @ExperimentalMaterial3Api
    @Composable
    private fun RenderContent(onItemClick: (item: ListEntity) -> Unit) {
        Column(
            modifier = Modifier
                .padding(vertical = 10.dp, horizontal = 20.dp)
                .fillMaxHeight()
        ) {
            Text(
                text = "Todo List",
                fontSize = 30.sp,
                modifier = Modifier
                    .padding(bottom = 10.dp, top = 10.dp)
            )
            if(todoList.size <= 0 ) {
                Text(
                    modifier = Modifier
                        .padding(top = 40.dp)
                        .fillMaxWidth()
                        .weight(1f),
                    fontSize = 26.sp,
                    text = "No Data",
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    for(i in 0 until todoList.size) {
                        item {
                            Row (
                                modifier = Modifier
                                    .clickable { onItemClick(todoList[i]) }
                                    .fillMaxWidth()
                                    .background(
                                        color = if (todoList[i].hasExpired > 0) Color(
                                            0xfff07d7d
                                        ) else (if (todoList[i].hasToday > 0) Color(0xfff7d474) else Color.Transparent)
                                    ),
                            ) {
                                Column (
                                    modifier = Modifier
                                        .padding(horizontal = 10.dp, vertical = 16.dp)
                                        .weight(1f)
                                ) {
                                    Text(text = todoList[i].name, fontSize = 20.sp)
                                    Text(text = "Nearest Item Due Date: ${todoList[i].latestDueDate}", fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
                                }
                                RenderEditButton(todoList[i].id, i)
                            }
                            if(i < todoList.size - 1) {
                                HorizontalDivider(color = Color.LightGray)
                            }
                        }
                    }
                }
            }
            RenderAddButton()
        }
    }

    @Composable
    private fun RenderAddButton() {
        var showDialog by remember { mutableStateOf(false) }
        Button(
            shape = RectangleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = color
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            onClick = {
                listId = -1
                inputName.value = ""
                showDialog = true
            }
        ) {
            Text(text = "New list", fontSize = 20.sp)
        }
        if (showDialog) {
            ShowAddList(onDismiss = { showDialog = false })
        }
    }

    @Composable
    private fun RenderEditButton(id: Int, index: Int) {
        var showDialog by remember { mutableStateOf(false) }
        TextButton (
            onClick = {
                showDialog = true
                listId = id
                inputName.value = todoList[index].name
            },
            modifier = Modifier.padding(0.dp)
        ) {
            Text(text = "Edit", color = color, fontSize = 16.sp)
        }
        if (showDialog) {
            ShowAddList(onDismiss = { showDialog = false })
        }
    }

    @Composable
    private fun ShowAddList(onDismiss: () -> Unit) {
        Dialog(
            onDismissRequest = { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .background(Color.White)
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = (if (listId > 0) "Edit List Name" else "List Name"),
                    fontSize = 20.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                TextField(
                    value = inputName.value,
                    textStyle = TextStyle(fontSize = 20.sp),
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent
                    ),
                    maxLines = 1,

                    placeholder = { Text("Enter list name") },
                    modifier = Modifier
                        .background(Color.White)
                        .padding(bottom = 10.dp)
                        .fillMaxWidth(),
                    onValueChange = {inputName.value = it}
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 8.dp)
                ) {
                    Button(
                        onClick = { onSaveList(onDismiss) },
                        modifier = Modifier.padding(end = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = color
                        ),
                    ) {
                        Text(text = "Save")
                    }
                    Button(
                        onClick = { onDismiss() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = color
                        ),
                    ) {
                        Text(text = "Close")
                    }
                }

            }
        }
    }

    private fun onListItemClick(item: ListEntity) {
        startActivity(createIntentTodoListActivity(item))
    }

    private fun onSaveList(onDismiss: () -> Unit) {
        val builder = AlertDialog.Builder(this).setTitle("Notification")
        if(inputName.value.isEmpty() || inputName.value.isNullOrEmpty() || inputName.value.isBlank()) {
            return builder.setMessage("Please Enter List Name").create().show()
        }
        if(inputName.value.length > 20) {
            return builder.setMessage("No More Than 20 Characters").create().show()
        }
        var c: Cursor = sdb.rawQuery("select ID from todolist where NAME = ?", arrayOf(inputName.value))
        if(c.count > 0) {
            return builder.setMessage("List Name Already Exists").create().show()
        }
        val row: ContentValues = ContentValues().apply{
            put("NAME", inputName.value)
        }
        try {
            if(listId > 0) {
                sdb.update("todolist", row, "id = ?", arrayOf(listId.toString()) )
                builder.setMessage("Update Success!")
            } else {
                sdb.insert("todolist", null, row)
                builder.setMessage("Create Success!")
            }
            listId = -1
            inputName.value = ""
            retrieveData()
            val dia = builder.create()
            dia.show()
        } catch (e: Exception) {
            builder.setMessage("Add Failed, please try later!")
            val dia = builder.create()
            dia.show()
        } finally {
            onDismiss()
        }
    }

    private fun retrieveData() {
        var c: Cursor = sdb.rawQuery("SELECT t.ID, t.NAME, MIN(CASE WHEN DATE(i.DUE_DATE) >= DATE('now') THEN DATE(i.DUE_DATE) ELSE NULL END) AS nearest_due_date, CASE WHEN EXISTS (SELECT 1 FROM todo_item i2 WHERE i2.LIST_ID = t.ID AND i2.STATE = 0 AND DATE(i2.DUE_DATE) = DATE('now')) THEN 1 ELSE 0 END AS HAS_TODAY, CASE WHEN EXISTS (SELECT 1 FROM todo_item i3 WHERE i3.LIST_ID = t.ID AND i3.STATE = 0 AND DATE(i3.DUE_DATE) < DATE('now')) THEN 1 ELSE 0 END AS HAS_EXPIRED FROM todolist t LEFT JOIN todo_item i ON t.ID = i.LIST_ID GROUP BY t.ID, t.NAME ORDER BY t.ID DESC;", null)
        c.moveToFirst()
        todoList.clear()
        for(i in 0 until c.count) {
            todoList.add(ListEntity(c.getInt(0), c.getString(1), c.getString(2) ?: "NA", c.getInt(3), c.getInt(4)))
            c.moveToNext()
        }
    }

    private fun createIntentTodoListActivity(item: ListEntity): Intent {
        var intent: Intent = Intent(this, TodoListActivity:: class.java).apply {
            putExtra("id", item.id)
            putExtra("name", item.name)
        }
        return intent
    }
}