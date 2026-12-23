/*
 * Copyright (C) 2026 Yugen AOSP
 * Licensed under the Apache License, Version 2.0
 */
package com.android.dialer.postcall;

import com.android.dialer.R;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.provider.ContactsContract;
import android.provider.ContactsContract.PhoneLookup;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import java.io.InputStream;

/** Post-call sheet: Call back / Message / Contact / Note / Remind me / Close. */
public class YugenPostCallActivity extends Activity {

  private static final String EXTRA_NUMBER = "yugen_number";
  private static final String PREFS = "yugen_call_notes";

  private String number;
  private String displayName;
  private long contactId = -1;

  public static void show(Context context, String number) {
    Intent intent = new Intent(context, YugenPostCallActivity.class);
    intent.putExtra(EXTRA_NUMBER, number);
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    context.startActivity(intent);
  }

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    Window w = getWindow();
    w.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
    setContentView(R.layout.yugen_post_call_sheet);

    number = getIntent().getStringExtra(EXTRA_NUMBER);
    if (number == null) {
      finish();
      return;
    }
    displayName = number;
    ImageView photo = findViewById(R.id.yugen_pc_photo);
    loadContact(photo);

    ((TextView) findViewById(R.id.yugen_pc_name)).setText(displayName);
    ((TextView) findViewById(R.id.yugen_pc_number)).setText(number);

    findViewById(R.id.yugen_pc_call_back)
        .setOnClickListener(
            v -> {
              startActivity(
                  new Intent(Intent.ACTION_CALL, Uri.fromParts("tel", number, null)));
              finish();
            });
    findViewById(R.id.yugen_pc_message)
        .setOnClickListener(
            v -> startActivity(new Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", number, null))));
    findViewById(R.id.yugen_pc_contact).setOnClickListener(v -> openContact());
    findViewById(R.id.yugen_pc_note).setOnClickListener(v -> showNoteDialog());
    findViewById(R.id.yugen_pc_remind).setOnClickListener(this::showReminderMenu);
    findViewById(R.id.yugen_pc_close).setOnClickListener(v -> finish());
  }

  private void loadContact(ImageView photo) {
    Uri lookup = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number));
    String[] proj = {PhoneLookup._ID, PhoneLookup.DISPLAY_NAME, PhoneLookup.PHOTO_URI};
    try (Cursor c = getContentResolver().query(lookup, proj, null, null, null)) {
      if (c != null && c.moveToFirst()) {
        contactId = c.getLong(0);
        String name = c.getString(1);
        if (name != null) {
          displayName = name;
        }
        String photoUri = c.getString(2);
        if (photoUri != null) {
          ContentResolver cr = getContentResolver();
          try (InputStream in = cr.openInputStream(Uri.parse(photoUri))) {
            Bitmap bmp = BitmapFactory.decodeStream(in);
            if (bmp != null) {
              photo.setImageBitmap(bmp);
            }
          } catch (Exception ignored) {
          }
        }
      }
    } catch (SecurityException ignored) {
    }
  }

  private void openContact() {
    Intent intent;
    if (contactId >= 0) {
      intent =
          new Intent(
              Intent.ACTION_VIEW,
              Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_URI, String.valueOf(contactId)));
    } else {
      intent = new Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI);
      intent.putExtra(ContactsContract.Intents.Insert.PHONE, number);
    }
    startActivity(intent);
  }

  private void showNoteDialog() {
    SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
    EditText input = new EditText(this);
    input.setHint(R.string.yugen_note_hint);
    input.setText(prefs.getString(number, ""));
    new AlertDialog.Builder(this)
        .setView(input)
        .setPositiveButton(
            R.string.yugen_save,
            (d, i) -> prefs.edit().putString(number, input.getText().toString()).apply())
        .setNegativeButton(android.R.string.cancel, null)
        .show();
  }

  private void showReminderMenu(View anchor) {
    PopupMenu menu = new PopupMenu(this, anchor);
    menu.getMenu().add(0, 15 * 60, 0, R.string.yugen_remind_15m);
    menu.getMenu().add(0, 60 * 60, 1, R.string.yugen_remind_1h);
    menu.getMenu().add(0, 3 * 60 * 60, 2, R.string.yugen_remind_3h);
    menu.setOnMenuItemClickListener(
        item -> {
          Intent timer =
              new Intent(AlarmClock.ACTION_SET_TIMER)
                  .putExtra(AlarmClock.EXTRA_LENGTH, item.getItemId())
                  .putExtra(
                      AlarmClock.EXTRA_MESSAGE, getString(R.string.yugen_reminder_title, displayName))
                  .putExtra(AlarmClock.EXTRA_SKIP_UI, true);
          startActivity(timer);
          return true;
        });
    menu.show();
  }
}
