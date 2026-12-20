package com.sembako.inventory_system.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PageController {

    @GetMapping("/login")
    public String loginPage(Authentication auth) {
        if (auth != null && auth.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication auth, Model model) {
        bindUser(auth, model, "dashboard", "Dashboard Gudang");
        return "dashboard";
    }

    @GetMapping("/barang")
    public String barang(Authentication auth, Model model) {
        bindUser(auth, model, "barang", "Data Barang & Satuan");
        return "barang";
    }

    @GetMapping("/kategori")
    public String kategori(Authentication auth, Model model) {
        bindUser(auth, model, "kategori", "Kategori Barang");
        return "kategori";
    }

    @GetMapping("/supplier")
    public String supplier(Authentication auth, Model model) {
        bindUser(auth, model, "supplier", "Data Supplier");
        return "supplier";
    }

    @GetMapping("/pesanan")
    public String pesanan(Authentication auth, Model model) {
        bindUser(auth, model, "pesanan", "Daftar Pesanan");
        return "pesanan";
    }

    @GetMapping("/pesanan/baru")
    public String pesananBaru(Authentication auth, Model model) {
        bindUser(auth, model, "pesanan", "Buat Pesanan Baru");
        model.addAttribute("pesananId", "");
        return "pesanan-form";
    }

    @GetMapping("/pesanan/{id}/edit")
    public String pesananEdit(@PathVariable Long id, Authentication auth, Model model) {
        bindUser(auth, model, "pesanan", "Ubah Draft Pesanan");
        model.addAttribute("pesananId", id);
        return "pesanan-form";
    }

    @GetMapping("/pesanan/{id}")
    public String pesananDetail(@PathVariable Long id, Authentication auth, Model model) {
        bindUser(auth, model, "pesanan", "Detail & Cetak Pesanan");
        model.addAttribute("pesananId", id);
        return "pesanan-detail";
    }

    @GetMapping("/pesanan/{id}/terima")
    public String pesananTerima(@PathVariable Long id, Authentication auth, Model model) {
        bindUser(auth, model, "pesanan", "Penerimaan Barang");
        model.addAttribute("pesananId", id);
        return "pesanan-terima";
    }

    @GetMapping("/faktur")
    public String faktur(Authentication auth, Model model) {
        bindUser(auth, model, "faktur", "Daftar Faktur & Pembayaran");
        return "faktur";
    }

    @GetMapping("/faktur/{id}")
    public String fakturDetail(@PathVariable Long id, Authentication auth, Model model) {
        bindUser(auth, model, "faktur", "Detail & Cetak Faktur");
        model.addAttribute("fakturId", id);
        return "faktur-detail";
    }

    @GetMapping("/stok")
    public String stok(Authentication auth, Model model) {
        bindUser(auth, model, "stok", "Barang Keluar & Riwayat Stok");
        return "stok";
    }

    private void bindUser(Authentication auth, Model model, String activeMenu, String pageTitle) {
        String role = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .map(r -> r.replace("ROLE_", ""))
                .orElse("");
        model.addAttribute("currentUsername", auth.getName());
        model.addAttribute("currentRole", role);
        model.addAttribute("isStaf", "STAF".equals(role));
        model.addAttribute("isOwner", "OWNER".equals(role));
        model.addAttribute("activeMenu", activeMenu);
        model.addAttribute("pageTitle", pageTitle);
    }
}
