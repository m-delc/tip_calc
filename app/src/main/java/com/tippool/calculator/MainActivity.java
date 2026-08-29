package com.tippool.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private EditText cashInput;
    private EditText serverInput;
    private EditText bartenderInput;
    private EditText barbackInput;
    private EditText runnerInput;
    private EditText busserInput;
    private TextView errorText;
    private TextView pointValueText;
    private TextView totalPointsText;
    private LinearLayout resultsPanel;
    private LinearLayout payoutRows;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cashInput = findViewById(R.id.cashInput);
        serverInput = findViewById(R.id.serverInput);
        bartenderInput = findViewById(R.id.bartenderInput);
        barbackInput = findViewById(R.id.barbackInput);
        runnerInput = findViewById(R.id.runnerInput);
        busserInput = findViewById(R.id.busserInput);
        errorText = findViewById(R.id.errorText);
        pointValueText = findViewById(R.id.pointValueText);
        totalPointsText = findViewById(R.id.totalPointsText);
        resultsPanel = findViewById(R.id.resultsPanel);
        payoutRows = findViewById(R.id.payoutRows);
        Button calculateButton = findViewById(R.id.calculateButton);

        InputFilter[] staffFilters = new InputFilter[]{new InputFilter.LengthFilter(2)};
        serverInput.setFilters(staffFilters);
        bartenderInput.setFilters(staffFilters);
        barbackInput.setFilters(staffFilters);
        runnerInput.setFilters(staffFilters);
        busserInput.setFilters(staffFilters);

        calculateButton.setOnClickListener(v -> calculate());
    }

    private void calculate() {
        hideError();
        String rawCash = cashInput.getText().toString().trim().replace(",", "");
        if (rawCash.isEmpty()) {
            showError("Enter the total cash pool.");
            return;
        }

        try {
            BigDecimal cash = new BigDecimal(rawCash);
            List<TipCalculator.Role> roles = new ArrayList<>();
            roles.add(new TipCalculator.Role("Server", 10, count(serverInput)));
            roles.add(new TipCalculator.Role("Bartender", 10, count(bartenderInput)));
            roles.add(new TipCalculator.Role("Barback", 6, count(barbackInput)));
            roles.add(new TipCalculator.Role("Runner", 5, count(runnerInput)));
            roles.add(new TipCalculator.Role("Busser", 4, count(busserInput)));

            TipCalculator.Result result = TipCalculator.calculate(cash, roles);
            render(result);
        } catch (NumberFormatException e) {
            showError("Enter a valid cash amount.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private int count(EditText input) {
        String text = input.getText().toString().trim();
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    private void render(TipCalculator.Result result) {
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
        pointValueText.setText("1 point = " + currency.format(result.pointValue));
        totalPointsText.setText(result.totalPoints + " total points");
        payoutRows.removeAllViews();

        for (int i = 0; i < result.payouts.size(); i++) {
            TipCalculator.Payout payout = result.payouts.get(i);
            payoutRows.addView(makePayoutRow(payout, currency, i < result.payouts.size() - 1));
        }
        resultsPanel.setVisibility(View.VISIBLE);
    }

    private View makePayoutRow(TipCalculator.Payout payout, NumberFormat currency, boolean addSpacing) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, addSpacing ? dp(14) : dp(8));

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView name = new TextView(this);
        name.setText(payout.role.name + " × " + payout.role.count);
        name.setTextSize(16);
        name.setTextColor(getColor(R.color.text_primary));
        name.setTypeface(name.getTypeface(), android.graphics.Typeface.BOLD);
        left.addView(name);

        TextView each = new TextView(this);
        each.setText(currency.format(payout.perPerson) + " each");
        each.setTextSize(13);
        each.setTextColor(getColor(R.color.text_secondary));
        left.addView(each);

        TextView total = new TextView(this);
        total.setText(currency.format(payout.roleTotal));
        total.setTextSize(18);
        total.setTextColor(getColor(R.color.text_primary));
        total.setTypeface(total.getTypeface(), android.graphics.Typeface.BOLD);

        row.addView(left);
        row.addView(total);
        return row;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void showError(String message) {
        resultsPanel.setVisibility(View.GONE);
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        errorText.setVisibility(View.GONE);
    }
}
