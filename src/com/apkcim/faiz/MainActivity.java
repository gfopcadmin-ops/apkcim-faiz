package com.apkcim.faiz;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apkcim.uikit.Ui;

/**
 * Bileşik Faiz — anapara + aylık düzenli ekleme ile aylık bileşik faiz simülasyonu,
 * yıl yıl tablo. APKCIM, com.apkcim.faiz. Çevrimdışı, reklamsız.
 */
public class MainActivity extends Activity {
    private static final int C1 = 0xFFD62839, C2 = 0xFFF0544F;
    private static final int DARK = 0xFF102A33, GOLD = 0xFFFFC857;

    private Ui ui;
    private EditText anapara, ekleme, oran, vade;
    private LinearLayout out;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        ui = new Ui(this);
        ui.statusBar(C1);
        LinearLayout root = ui.col();
        root.addView(ui.hero("APKCIM · Birikim", "Bileşik Faiz",
                "Anaparanız aylık faizle büyürken her ay üstüne eklediğiniz tutarı da hesaba katar; yıl yıl ne biriktiğini gösterir.", C1, C2));
        LinearLayout body = ui.body();
        root.addView(body);

        LinearLayout form = ui.card();
        form.addView(ui.tv("Başlangıç anaparası (TL)", 13, ui.muted, false));
        anapara = (EditText) ui.input("Ör: 50.000", false);
        form.addView(anapara, ui.match(6));

        form.addView(ui.tv("Her ay eklenen tutar (TL)", 13, ui.muted, false), ui.match(12));
        ekleme = (EditText) ui.input("Ör: 2.000 (eklemiyorsanız 0)", false);
        form.addView(ekleme, ui.match(6));

        form.addView(ui.tv("Yıllık faiz oranı (%) — aylık bileşik", 13, ui.muted, false), ui.match(12));
        oran = (EditText) ui.input("Ör: 42", false);
        form.addView(oran, ui.match(6));

        form.addView(ui.tv("Vade (yıl)", 13, ui.muted, false), ui.match(12));
        vade = (EditText) ui.input("Ör: 3", false);
        form.addView(vade, ui.match(6));
        body.addView(form);

        TextView calc = ui.button("Bileşik faizi hesapla", C1, C2);
        calc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        body.addView(calc);

        out = ui.col();
        body.addView(out);

        LinearLayout tip = ui.card();
        tip.addView(ui.tv("Formül", 16, ui.ink, true));
        tip.addView(ui.tv("Aylık bakiye = önceki bakiye × (1 + yıllık oran ÷ 12) + aylık ekleme. Yıllık oran 12'ye bölünür, bileşik etki her ay işler. Bankaların mevduat faizini günlük işlettiği durumda sonuç biraz daha yüksek çıkabilir; stopaj (gelir vergisi kesintisi) ve banka masrafları hesaba katılmamıştır.", 13, ui.muted, false), ui.match(8));
        body.addView(tip);

        setContentView(ui.scroll(root));
    }

    private void kv(LinearLayout box, String k, String v, int col, boolean bold) {
        LinearLayout r = ui.row();
        r.setPadding(0, ui.dp(6), 0, ui.dp(6));
        r.addView(ui.tv(k, 13.5f, 0xFFB9CBD0, false), ui.weight(1f));
        TextView c = ui.tv(v, 14.5f, col, bold);
        c.setGravity(android.view.Gravity.END);
        r.addView(c);
        box.addView(r);
    }

    private void calc() {
        out.removeAllViews();
        double p = Ui.parse(anapara.getText().toString());
        String ek = ekleme.getText().toString().trim();
        double m = ek.length() == 0 ? 0 : Ui.parse(ek);
        double r = Ui.parse(oran.getText().toString());
        double y = Ui.parse(vade.getText().toString());
        if (Double.isNaN(p) || p < 0 || p > 1e12) { ui.toast("Geçerli bir anapara girin"); return; }
        if (Double.isNaN(m) || m < 0) { ui.toast("Aylık ekleme 0 veya daha büyük olmalı"); return; }
        if (Double.isNaN(r) || r < 0 || r > 300) { ui.toast("Faiz oranı 0 ile 300 arasında olmalı"); return; }
        if (Double.isNaN(y) || y <= 0 || y > 40) { ui.toast("Vade 1 ile 40 yıl arasında olmalı"); return; }
        if (y != Math.rint(y)) { ui.toast("Vadeyi tam yıl olarak girin"); return; }
        int years = (int) y;
        double monthly = r / 100.0 / 12.0;
        double bal = p, invested = p;
        StringBuilder rows = new StringBuilder();
        for (int yy = 1; yy <= years; yy++) {
            for (int mo = 0; mo < 12; mo++) { bal = bal * (1 + monthly) + m; invested += m; }
            rows.append("YIL|").append(yy).append("|").append(Ui.money(invested)).append("|").append(Ui.money(bal)).append("|").append(Ui.money(bal - invested)).append("\n");
        }
        double gain = bal - invested;
        LinearLayout panel = ui.panel(DARK, 26, 18);
        panel.setLayoutParams(ui.match(16));
        panel.addView(ui.tv(years + " YIL SONUNDA BİRİKİM", 11.5f, 0xFFB9CBD0, true));
        panel.addView(ui.tv(Ui.money(bal), 32, GOLD, true));
        panel.addView(ui.divider());
        kv(panel, "Başlangıç anaparası", Ui.money(p), 0xFFFFFFFF, false);
        kv(panel, "Toplam ekleme (" + years * 12 + " ay)", Ui.money(m * years * 12), 0xFFFFFFFF, false);
        kv(panel, "Yatırdığınız toplam", Ui.money(invested), 0xFFFFFFFF, false);
        kv(panel, "Faiz kazancı", "+" + Ui.money(gain), GOLD, true);
        out.addView(panel);

        LinearLayout tc = ui.card();
        tc.addView(ui.tv("Yıl yıl büyüme", 15.5f, ui.ink, true));
        for (String line : rows.toString().split("\n")) {
            if (line.isEmpty()) continue;
            String[] c = line.split("\\|");
            tc.addView(ui.kv(c[1] + ". yıl · yatırılan " + c[2] + " · kazanç " + c[4], c[3], ui.ink, false));
        }
        tc.addView(ui.tv("Kazanç = o güne kadar yatırdığınız paranın üzerine gelen faiz.", 12, ui.muted, false), ui.match(8));
        out.addView(tc);
        out.requestFocus();
    }
}
