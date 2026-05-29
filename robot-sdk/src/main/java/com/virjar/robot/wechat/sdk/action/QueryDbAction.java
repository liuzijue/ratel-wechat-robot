package com.virjar.robot.wechat.sdk.action;

import android.util.Log;

import com.virjar.robot.wechat.sdk.Config;
import com.virjar.robot.wechat.sdk.service.db.DbHelper;
import com.virjar.robot.wechat.sdk.service.db.ObjectCursorMapper;
import com.virjar.sekiro.api.ActionHandler;
import com.virjar.sekiro.api.SekiroRequest;
import com.virjar.sekiro.api.SekiroResponse;
import com.virjar.sekiro.api.databind.AutoBind;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class QueryDbAction implements ActionHandler {

    private static final Set<String> ALLOWED_TABLES = new HashSet<>(Arrays.asList(
            "rcontact", "message"
    ));

    @Override
    public String action() {
        return "queryWithSql";
    }

    @AutoBind
    private String sql;

    @Override
    public void handleRequest(SekiroRequest sekiroRequest, SekiroResponse sekiroResponse) {
        if (sql == null || sql.trim().isEmpty()) {
            sekiroResponse.failed("sql parameter is required");
            return;
        }

        String normalized = sql.trim().toLowerCase(Locale.US);

        if (!normalized.startsWith("select ")) {
            sekiroResponse.failed("only SELECT queries are allowed");
            return;
        }

        if (normalized.contains(";")) {
            sekiroResponse.failed("multiple statements are not allowed");
            return;
        }

        String[] dangerous = {"insert ", "update ", "delete ", "drop ", "alter ", "create ",
                "replace ", "attach ", "detach ", "pragma ", "grant ", "revoke "};
        for (String keyword : dangerous) {
            if (normalized.contains(keyword)) {
                sekiroResponse.failed("forbidden SQL keyword detected: " + keyword.trim());
                return;
            }
        }

        boolean tableAllowed = false;
        for (String table : ALLOWED_TABLES) {
            if (normalized.contains(table)) {
                tableAllowed = true;
                break;
            }
        }
        if (!tableAllowed) {
            sekiroResponse.failed("query must target an allowed table: " + ALLOWED_TABLES);
            return;
        }

        Log.i(Config.TAG, "executing validated query: " + sql);
        sekiroResponse.success(
                DbHelper.queryModels(sql, null, ObjectCursorMapper.instance)
        );
    }
}
