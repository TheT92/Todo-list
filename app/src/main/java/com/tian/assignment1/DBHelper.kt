package com.tian.assignment1

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context, name: String, factory: SQLiteDatabase.CursorFactory?, version: Int)
    : SQLiteOpenHelper(context, name, factory, version)
{
    private val CREATE_TABLE_TODOLIST: String = "create table todolist(" +
            "ID integer primary key autoincrement," +
            "NAME string)"
    private val CREATE_TABLE_TODO_ITEM: String = "create table todo_item(" +
            "ID integer primary key autoincrement," +
            "LIST_ID integer," +
            "NAME string," +
            "DUE_DATE string," +
            "STATE integer)"

//    private val DROP_TABLE_TODOLIST: String = "drop table todolist"
//    private val DROP_TABLE_TODO_ITEM: String = "drop table todo_item"

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(CREATE_TABLE_TODOLIST)
        db?.execSQL(CREATE_TABLE_TODO_ITEM)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL(CREATE_TABLE_TODOLIST)
        db?.execSQL(CREATE_TABLE_TODO_ITEM)
    }
}