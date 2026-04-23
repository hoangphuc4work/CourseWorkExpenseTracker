package com.example.courseworkexpensetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.List;

public class ProjectDatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "project_tracker.db";
    private static final int DB_VERSION = 5; // Unified with ExpenseDatabaseHelper
    public static final String TABLE_PROJECTS = "projects";

    public static final String COL_ID = "_id";
    public static final String COL_PROJECT_ID = "project_id";
    public static final String COL_NAME = "project_name";
    public static final String COL_DESC = "project_desc";
    public static final String COL_START = "start_date";
    public static final String COL_END = "end_date";
    public static final String COL_MANAGER = "project_manager";
    public static final String COL_STATUS = "project_status";
    public static final String COL_BUDGET = "project_budget";
    public static final String COL_REQ = "special_req";
    public static final String COL_CLIENT = "client_dept";
    public static final String COL_PRIORITY = "priority_level";
    public static final String COL_LOC = "project_location";
    public static final String COL_EMAIL = "contact_email";

    private static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_PROJECTS + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_PROJECT_ID + " TEXT UNIQUE NOT NULL, " +
            COL_NAME + " TEXT NOT NULL, " + COL_DESC + " TEXT, " +
            COL_START + " TEXT NOT NULL, " + COL_END + " TEXT NOT NULL, " +
            COL_MANAGER + " TEXT NOT NULL, " + COL_STATUS + " TEXT NOT NULL, " +
            COL_BUDGET + " REAL NOT NULL, " + COL_REQ + " TEXT, " +
            COL_CLIENT + " TEXT, " + COL_PRIORITY + " INTEGER DEFAULT 1, " +
            COL_LOC + " TEXT, " + COL_EMAIL + " TEXT)";

    public ProjectDatabaseHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) { db.execSQL(CREATE_TABLE); }

    @Override public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        // Safe upgrade: ensure table exists without dropping it
        db.execSQL(CREATE_TABLE);
    }
    
    @Override public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Prevent data loss on accidental downgrades
    }

    public long insertProject(Project p) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_PROJECT_ID, p.getProjectId()); v.put(COL_NAME, p.getProjectName());
        v.put(COL_DESC, p.getProjectDescription()); v.put(COL_START, p.getStartDate());
        v.put(COL_END, p.getEndDate()); v.put(COL_MANAGER, p.getProjectManager());
        v.put(COL_STATUS, p.getProjectStatus()); v.put(COL_BUDGET, p.getProjectBudget());
        v.put(COL_REQ, p.getSpecialRequirements()); v.put(COL_CLIENT, p.getClientDepartmentInfo());
        v.put(COL_PRIORITY, p.getPriorityLevel()); v.put(COL_LOC, p.getProjectLocation());
        v.put(COL_EMAIL, p.getContactEmail());
        return db.insertWithOnConflict(TABLE_PROJECTS, null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<Project> getAllProjects() {
        List<Project> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_PROJECTS, null, null, null, null, null, COL_START + " DESC");
        if (c != null && c.moveToFirst()) {
            do { list.add(cursorToProject(c)); } while (c.moveToNext());
            c.close();
        }
        return list;
    }

    public Project getProjectById(String projectId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_PROJECTS, null, COL_PROJECT_ID + "=?", new String[]{projectId}, null, null, null);
        Project p = null;
        if (c != null && c.moveToFirst()) {
            p = cursorToProject(c);
            c.close();
        }
        return p;
    }

    public int updateProject(Project p) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_NAME, p.getProjectName()); v.put(COL_DESC, p.getProjectDescription());
        v.put(COL_START, p.getStartDate()); v.put(COL_END, p.getEndDate());
        v.put(COL_MANAGER, p.getProjectManager()); v.put(COL_STATUS, p.getProjectStatus());
        v.put(COL_BUDGET, p.getProjectBudget()); v.put(COL_REQ, p.getSpecialRequirements());
        v.put(COL_CLIENT, p.getClientDepartmentInfo()); v.put(COL_PRIORITY, p.getPriorityLevel());
        v.put(COL_LOC, p.getProjectLocation()); v.put(COL_EMAIL, p.getContactEmail());
        return db.update(TABLE_PROJECTS, v, COL_PROJECT_ID + "=?", new String[]{p.getProjectId()});
    }

    public void deleteProject(String projectId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PROJECTS, COL_PROJECT_ID + "=?", new String[]{projectId});
    }

    public List<Project> searchProjects(String nameDesc, String status, String manager) {
        List<Project> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        StringBuilder sql = new StringBuilder("SELECT * FROM " + TABLE_PROJECTS + " WHERE 1=1");
        List<String> args = new ArrayList<>();
        if (!TextUtils.isEmpty(nameDesc)) {
            sql.append(" AND (" + COL_NAME + " LIKE ? OR " + COL_DESC + " LIKE ?)");
            String like = "%" + nameDesc.trim() + "%"; args.add(like); args.add(like);
        }
        if (!TextUtils.isEmpty(status)) { sql.append(" AND " + COL_STATUS + " = ?"); args.add(status.trim()); }
        if (!TextUtils.isEmpty(manager)) { sql.append(" AND " + COL_MANAGER + " LIKE ?"); args.add("%" + manager.trim() + "%"); }
        sql.append(" ORDER BY " + COL_START + " DESC");
        Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]));
        if (c != null && c.moveToFirst()) {
            do { list.add(cursorToProject(c)); } while (c.moveToNext());
            c.close();
        }
        return list;
    }

    private Project cursorToProject(Cursor c) {
        Project p = new Project();
        p.setProjectId(c.getString(c.getColumnIndexOrThrow(COL_PROJECT_ID)));
        p.setProjectName(c.getString(c.getColumnIndexOrThrow(COL_NAME)));
        p.setProjectDescription(c.getString(c.getColumnIndexOrThrow(COL_DESC)));
        p.setStartDate(c.getString(c.getColumnIndexOrThrow(COL_START)));
        p.setEndDate(c.getString(c.getColumnIndexOrThrow(COL_END)));
        p.setProjectManager(c.getString(c.getColumnIndexOrThrow(COL_MANAGER)));
        p.setProjectStatus(c.getString(c.getColumnIndexOrThrow(COL_STATUS)));
        p.setProjectBudget(c.getDouble(c.getColumnIndexOrThrow(COL_BUDGET)));
        p.setSpecialRequirements(c.getString(c.getColumnIndexOrThrow(COL_REQ)));
        p.setClientDepartmentInfo(c.getString(c.getColumnIndexOrThrow(COL_CLIENT)));
        p.setPriorityLevel(c.getInt(c.getColumnIndexOrThrow(COL_PRIORITY)));
        p.setProjectLocation(c.getString(c.getColumnIndexOrThrow(COL_LOC)));
        p.setContactEmail(c.getString(c.getColumnIndexOrThrow(COL_EMAIL)));
        return p;
    }
}