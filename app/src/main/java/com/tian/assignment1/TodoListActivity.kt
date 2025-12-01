package com.tian.assignment1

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@ExperimentalFoundationApi
@ExperimentalMaterial3Api
class TodoListActivity: ComponentActivity() {
    private lateinit var dbh: DBHelper
    private lateinit var sdb: SQLiteDatabase
    private var listId: Int = -1
    private var listName: String = ""
    private var totalCount: Int = 0
    private var completed: Int = 0
    private val color = Color(0xFF1890FF)
    private data class ListEntity (
        val id: Int,
        val name: String,
    )
    private data class TodoItem (
        val id: Int,
        val name: String,
        val dueDate: String,
        val state: Int
    )
    private var filterList = mutableStateListOf<ListEntity>()


    private var todoItems = mutableStateListOf<TodoItem>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        listId = intent.getIntExtra("id", -1)
        listName = intent.getStringExtra("name").toString()
        setContent {

            RenderContent(onItemClick = { task -> onListItemClick(task) })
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
    private fun RenderContent(onItemClick: (task: TodoItem) -> Unit) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 20.dp).fillMaxHeight().fillMaxWidth(),
//                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$listName Todo Items",
                fontSize = 24.sp,
                modifier = Modifier
                    .padding(bottom = 6.dp, top = 10.dp)
            )
            Text(
                text = "$completed Completed / $totalCount Total",
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 10.dp)

            )
            if(todoItems.size <= 0 ) {
                Text(
                    modifier = Modifier.padding(top = 40.dp).fillMaxWidth().weight(1f),
                    fontSize = 26.sp,
                    text = "No Data",
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 0.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    for(i in 0 until todoItems.size) {
                        item {
                            Row (
                                modifier = Modifier.clickable { onItemClick(todoItems[i]) }.fillMaxWidth().padding(vertical = 10.dp),
                            ) {
                                Checkbox(
                                    modifier = Modifier.padding(start = 0.dp),
                                    checked = todoItems[i].state > 0,
                                    onCheckedChange = { state -> onUpdateState(state, todoItems[i].id)
                                    }
                                )
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = todoItems[i].name, fontSize = 20.sp, modifier = Modifier.padding(bottom = 10.dp))
                                    Text(text = todoItems[i].dueDate, fontSize = 14.sp)
                                }
                                RenderMoveButton(todoItems[i].id)
                                RenderDelButton(todoItems[i].id)
                            }
                            if(i < todoItems.size - 1) {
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

        Button(
            shape = RectangleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = color
            ),
            modifier = Modifier.fillMaxWidth().height(50.dp),
            onClick = { onAddTodoItem() }
        ) {
            Text(text = "Add Todo Item", fontSize = 20.sp, textAlign = TextAlign.Center)
        }
    }

    private fun onUpdateState(state: Boolean, id: Int) {
        val row: ContentValues = ContentValues().apply{
            put("STATE", if(state) 1 else 0)
        }
        sdb.update("todo_item", row, "id = ?", arrayOf(id.toString()) )
        retrieveData()
    }

    private fun retrieveData() {
        if(listId < 0) return;
        val table_name: String = "todo_item"
        val columns: Array<String> = arrayOf("ID", "NAME", "DUE_DATE", "STATE")
        val where: String? = "LIST_ID = $listId"
        val where_args: Array<String>? = null
        val group_by: String? = null
        val having: String? = null
        val order_by: String? = null

        val cursor = sdb.rawQuery("select count(*) from $table_name where LIST_ID = $listId", null)
        totalCount = if(cursor.moveToFirst()) cursor.getInt(0) else 0
        val cursor2 = sdb.rawQuery("select count(*) from $table_name where LIST_ID = $listId and STATE = 1", null)
        completed = if(cursor2.moveToFirst()) cursor2.getInt(0) else 0


        var c: Cursor = sdb.query(table_name, columns, where, where_args, group_by, having, order_by)
        var sb: StringBuilder = StringBuilder()
        c.moveToFirst()
        todoItems.clear()
        for(i in 0 until c.count) {
            todoItems.add(TodoItem(c.getInt(0).toInt(), c.getString(1).toString(), c.getString(2).toString(), c.getInt(3)))
            c.moveToNext()

        }
    }

    @Composable
    private fun RenderMoveButton(id: Int) {
        var showDialog by remember { mutableStateOf(false) }
        TextButton(
            onClick = { showDialog = true }
        ) {
            Text(text="Move", color = color)
        }
        if(showDialog) {
            RenderMoveDialog(id, onDismiss = { showDialog = false })
        }
    }

    @Composable
    private fun RenderDelButton(id: Int) {
        var showDialog by remember { mutableStateOf(false) }
        TextButton(
            onClick = { showDialog = true }
        ) {
            Text(text="Delete", color = Color.Red)
        }
        if(showDialog) {
            RenderDeleteDialog(id, onDismiss = { showDialog = false })
        }
    }

    private fun onListItemClick(task: TodoItem) {
        startActivity(createIntentTodoItemActivity(task))
    }

    private fun onAddTodoItem() {
        startActivity(createIntentTodoItemActivity(null))
    }

    @Composable
    private fun RenderDeleteDialog(id: Int, onDismiss: () -> Unit) {
        Dialog(
            onDismissRequest = onDismiss
        ) {
            Column (
                modifier = Modifier
                    .background(Color.White)
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Confirmation",
                    fontSize = 20.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                Text(
                    text = "Are you sure you want to delete the Todo Item?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight(300),
                    lineHeight = 24.sp
                )
                Row(
                    modifier = Modifier.align(Alignment.End).padding(top = 8.dp)
                ) {
                    Button(
                        onClick = { onDeleteItem(id, onDismiss) },
                        modifier = Modifier.padding(end = 10.dp)
                    ) {
                        Text(text = "Confirm")
                    }
                    Button(
                        onClick = { onDismiss() },
                    ) {
                        Text(text = "Cancel")
                    }
                }
            }
        }
    }

    @Composable
    private fun RenderMoveDialog(id: Int, onDismiss: () -> Unit) {
        retrieveList()
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            sheetState = sheetState,
            modifier = Modifier.fillMaxHeight(0.8f),
            onDismissRequest = onDismiss,
            content = {
                Column (
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight() // 设置为90%的高度
                        .padding(vertical = 0.dp, horizontal = 20.dp),
                ) {
                    Text(
                        text = "Select the list to move into",
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp, top = 0.dp)
                    )
                    LazyColumn (
                        modifier = Modifier.weight(1f)
                    ){
                        for(i in 0 until filterList.size) {
                            item {
                                ListItem(
                                    modifier = Modifier.clickable { onMoveToList(filterList[i].id, id, onDismiss) },
                                    headlineContent = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = filterList[i].name, fontSize = 20.sp)
                                        }
                                    },
                                )
                                if(i < filterList.size - 1) {
                                    HorizontalDivider(color = Color.LightGray)
                                }
                            }
                        }
                    }
                }
            }
        )
    }

    private fun onMoveToList(targetId: Int, itemId: Int, callback: () -> Unit) {


        var builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Notification")
        try {
            val row: ContentValues = ContentValues().apply{
                put("LIST_ID", targetId)
            }
            sdb.update("todo_item", row, "id = ?", arrayOf(itemId.toString()) )
            retrieveData()
            builder.setMessage("Move Success!")
            retrieveData()
            val dia = builder.create()
            dia.show()
        } catch (e: Exception) {
            builder.setMessage("Move Failed, please try later!")
            val dia = builder.create()
            dia.show()
        } finally {
            callback()
        }
    }

    private fun retrieveList() {
        val table_name: String = "todolist"
        val columns: Array<String> = arrayOf("ID", "NAME")
        val where: String? = "id != ?"
        val where_args: Array<String>? = arrayOf(listId.toString())
        val group_by: String? = null
        val having: String? = null
        val order_by: String? = "ID DESC"

        var c: Cursor = sdb.query(table_name, columns, where, where_args, group_by, having, order_by)
        var sb: StringBuilder = StringBuilder()
        c.moveToFirst()
        filterList.clear()
        for(i in 0 until c.count) {
            filterList.add(ListEntity(c.getInt(0).toInt(), c.getString(1).toString()))
            c.moveToNext()
        }
    }

    private fun onDeleteItem(id: Int, onDismiss: () -> Unit) {
        var builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Notification")
        try {
            sdb.delete("todo_item", "id = ?", arrayOf(id.toString()))
            builder.setMessage("Delete Success!")
            retrieveData()
            val dia = builder.create()
            dia.show()
        } catch (e: Exception) {
            builder.setMessage("Delete Failed, please try later!")
            val dia = builder.create()
            dia.show()
        } finally {
            onDismiss()
        }
    }

    private fun createIntentTodoItemActivity(task: TodoItem?): Intent {
        var intent: Intent = Intent(this, TodoItemActivity:: class.java).apply {
            putExtra("listId", listId)
            if(task != null && task.id > -1) {
                putExtra("id", task.id)
                putExtra("name", task.name)
                putExtra("dueDate", task.dueDate)
            }
        }
        return intent
    }
}