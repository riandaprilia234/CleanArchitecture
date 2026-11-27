package com.rianda.teh_kota.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.rianda.teh_kota.data.entity.UserEntity;

public class SessionManager {

    private static final String PREF_NAME = "orderflow_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_OUTLET_ID = "outlet_id";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void saveUserSession(UserEntity user) {
        if (user == null) return;
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putLong(KEY_USER_ID, user.getId_user() != null ? user.getId_user() : 0L);
        editor.putString(KEY_USER_NAME, user.getNama());
        editor.putString(KEY_USER_ROLE, user.getRole());
        editor.putString(KEY_OUTLET_ID, user.getId_outlet());
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public UserEntity getCurrentUser() {
        if (!isLoggedIn()) return null;
        UserEntity user = new UserEntity();
        user.setId_user(pref.getLong(KEY_USER_ID, 0L));
        user.setNama(pref.getString(KEY_USER_NAME, ""));
        user.setRole(pref.getString(KEY_USER_ROLE, ""));
        user.setId_outlet(pref.getString(KEY_OUTLET_ID, ""));
        return user;
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
