package com.example.lab_individualassignment;

import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.widget.TextView;

public class AboutActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        setTitle(R.string.title_about);
        upNavigation();
        ((TextView) findViewById(R.id.tvWebsite)).setMovementMethod(LinkMovementMethod.getInstance());
    }
}
