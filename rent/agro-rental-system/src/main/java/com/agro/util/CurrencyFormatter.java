package com.agro.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

@Component("currencyFormatter")
public class CurrencyFormatter {

    public String format(Object amountObj, Locale locale) {
        if (amountObj == null) return "-";

        BigDecimal amount;
        try {
            if (amountObj instanceof BigDecimal) {
                amount = (BigDecimal) amountObj;
            } else if (amountObj instanceof Number) {
                amount = BigDecimal.valueOf(((Number) amountObj).doubleValue());
            } else {
                amount = new BigDecimal(amountObj.toString());
            }
        } catch (Exception e) {
            // fallback to toString
            return amountObj.toString();
        }

        try {
            NumberFormat fmt = NumberFormat.getCurrencyInstance(locale != null ? locale : Locale.getDefault());
            return fmt.format(amount.doubleValue());
        } catch (Exception e) {
            // fallback: show with 2 decimals and no currency symbol
            return String.format("%.2f", amount.doubleValue());
        }
    }
}
