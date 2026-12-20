package com.sembako.inventory_system;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StokSembakoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private MockHttpSession loginAs(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("sukses"))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    void unauthenticatedAndInvalidLoginAreRejected() throws Exception {
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"staf\",\"password\":\"salah\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void allTemplatesRenderCleanlyWithoutEmDash() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lang=\"id\"")))
                .andExpect(content().string(not(containsString("—"))));

        MockHttpSession stafSession = loginAs("staf", "staf123");
        String[] pages = {"/dashboard", "/barang", "/kategori", "/supplier", "/pesanan", "/pesanan/baru", "/faktur", "/stok"};
        for (String page : pages) {
            mockMvc.perform(get(page).session(stafSession))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("lang=\"id\"")))
                    .andExpect(content().string(not(containsString("—"))));
        }
    }

    @Test
    void fullEndToEndWorkflowAndRbacEnforcedOnLiveMySql() throws Exception {
        MockHttpSession stafSession = loginAs("staf", "staf123");
        MockHttpSession ownerSession = loginAs("owner", "owner123");

        // Owner cannot create master data
        mockMvc.perform(post("/api/kategori")
                        .session(ownerSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"namaKategori\":\"Terlarang\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/pesanan/baru").session(ownerSession))
                .andExpect(status().is3xxRedirection());

        // UC-02 Kategori & Barang with inline multi-unit conversion + second barang
        MvcResult katRes = mockMvc.perform(post("/api/kategori")
                        .session(stafSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"namaKategori\":\"Beras Uji\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long katId = objectMapper.readTree(katRes.getResponse().getContentAsString()).get("kategoriId").asLong();

        // UC-03 Supplier
        MvcResult supRes = mockMvc.perform(post("/api/supplier")
                        .session(stafSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"namaSupplier\":\"PT Sumber Uji\",\"alamat\":\"Jl. Gudang 1\",\"noTelepon\":\"08123456\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long supId = objectMapper.readTree(supRes.getResponse().getContentAsString()).get("supplierId").asLong();

        String barangBody1 = "{\"kodeBarang\":\"UJI-BRS-01\",\"namaBarang\":\"Beras Uji 5kg\",\"kategoriId\":" + katId
                + ",\"satuanDasar\":\"pcs\",\"stok\":5,\"stokMinimum\":10,"
                + "\"satuanList\":[{\"satuanBesar\":\"dus\",\"isiKonversi\":50},{\"satuanBesar\":\"slop\",\"isiKonversi\":10}]}";
        mockMvc.perform(post("/api/barang")
                        .session(stafSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(barangBody1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.satuanList.length()").value(2));

        // Duplicate kodeBarang must fail with 400
        mockMvc.perform(post("/api/barang")
                        .session(stafSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(barangBody1))
                .andExpect(status().isBadRequest());

        String barangBody2 = "{\"kodeBarang\":\"UJI-MNY-01\",\"namaBarang\":\"Minyak Uji 1L\",\"kategoriId\":" + katId
                + ",\"satuanDasar\":\"pcs\",\"stok\":0,\"stokMinimum\":5}";
        mockMvc.perform(post("/api/barang")
                        .session(stafSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(barangBody2))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/barang/UJI-BRS-01/supplier")
                        .session(stafSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"supplierId\":" + supId + ",\"hargaBeli\":65000}"))
                .andExpect(status().isCreated());

        // UC-04 Multi-item Pesanan (2 different barang for 1 supplier) DRAFT -> DIAJUKAN
        MvcResult psnRes = mockMvc.perform(post("/api/pesanan")
                        .session(stafSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"supplierId\":" + supId + ",\"ajukanLangsung\":false,"
                                + "\"items\":["
                                + "{\"kodeBarang\":\"UJI-BRS-01\",\"satuan\":\"dus\",\"jumlahPesan\":2,\"hargaSatuan\":3250000},"
                                + "{\"kodeBarang\":\"UJI-MNY-01\",\"satuan\":\"pcs\",\"jumlahPesan\":5,\"hargaSatuan\":18000}"
                                + "]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andReturn();
        JsonNode psnNode = objectMapper.readTree(psnRes.getResponse().getContentAsString());
        long pesananId = psnNode.get("pesananId").asLong();
        long detailId1 = psnNode.get("items").get(0).get("detailPesananId").asLong();
        long detailId2 = psnNode.get("items").get(1).get("detailPesananId").asLong();

        mockMvc.perform(put("/api/pesanan/" + pesananId + "/ajukan").session(stafSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIAJUKAN"));

        // UC-05 Staf forbidden; Owner must provide metodeBayar on approval
        mockMvc.perform(put("/api/pesanan/" + pesananId + "/status")
                        .session(stafSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DISETUJUI\",\"metodeBayar\":\"CASH\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/pesanan/" + pesananId + "/status")
                        .session(ownerSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DISETUJUI\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/pesanan/" + pesananId + "/status")
                        .session(ownerSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DISETUJUI\",\"metodeBayar\":\"KREDIT\",\"tenorHari\":14}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISETUJUI"))
                .andExpect(jsonPath("$.metodeBayar").value("KREDIT"))
                .andExpect(jsonPath("$.tenorHari").value(14));

        // Dashboard shows approved order ready for Staf receipt
        mockMvc.perform(get("/api/dashboard").session(stafSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPesananDisetujui").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.pesananDisetujuiList[0].pesananId").value(pesananId));

        // UC-06 Staf receives both items using Owner's payment terms
        MvcResult trmRes = mockMvc.perform(post("/api/pesanan/" + pesananId + "/terima")
                        .session(stafSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":["
                                + "{\"detailPesananId\":" + detailId1 + ",\"jumlahDiterima\":2},"
                                + "{\"detailPesananId\":" + detailId2 + ",\"jumlahDiterima\":5}"
                                + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusBayar").value("BELUM_LUNAS"))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.totalBayar").value(6590000.0))
                .andReturn();
        long fakturId = objectMapper.readTree(trmRes.getResponse().getContentAsString()).get("fakturId").asLong();

        // Dashboard shows unpaid KREDIT invoice immediately (even before H-7 due window)
        mockMvc.perform(get("/api/dashboard").session(stafSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalFakturKreditBelumLunas").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.fakturKreditBelumLunasList[*].fakturId",
                        org.hamcrest.Matchers.hasItem((int) fakturId)));

        // Stock updated: UJI-BRS-01: 5 + (2 * 50) = 105; UJI-MNY-01: 0 + 5 = 5
        mockMvc.perform(get("/api/barang/UJI-BRS-01").session(stafSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stok").value(105));
        mockMvc.perform(get("/api/barang/UJI-MNY-01").session(stafSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stok").value(5));

        // UC-07 Pay Kredit Invoice -> LUNAS, repeat payment rejected
        mockMvc.perform(put("/api/faktur/" + fakturId + "/bayar").session(stafSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusBayar").value("LUNAS"));

        mockMvc.perform(put("/api/faktur/" + fakturId + "/bayar").session(stafSession))
                .andExpect(status().isBadRequest());

        // UC-08 Barang Keluar Batch (multi-item) & Reject Over-Stock + Owner 403
        mockMvc.perform(post("/api/stok/keluar/batch")
                        .session(ownerSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alasan\":\"Pindah ke toko\",\"items\":[{\"kodeBarang\":\"UJI-BRS-01\",\"jumlah\":1}]}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/stok/keluar/batch")
                        .session(stafSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alasan\":\"Pindah ke toko\",\"items\":["
                                + "{\"kodeBarang\":\"UJI-BRS-01\",\"jumlah\":5},"
                                + "{\"kodeBarang\":\"UJI-MNY-01\",\"jumlah\":2}"
                                + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(post("/api/stok/keluar/batch")
                        .session(stafSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alasan\":\"Rusak\",\"items\":["
                                + "{\"kodeBarang\":\"UJI-BRS-01\",\"jumlah\":1},"
                                + "{\"kodeBarang\":\"UJI-MNY-01\",\"jumlah\":999}"
                                + "]}"))
                .andExpect(status().isBadRequest());

        MvcResult brgAfter = mockMvc.perform(get("/api/barang/UJI-BRS-01").session(stafSession))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals(100, objectMapper.readTree(brgAfter.getResponse().getContentAsString()).get("stok").asInt());

        MvcResult brgAfter2 = mockMvc.perform(get("/api/barang/UJI-MNY-01").session(stafSession))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals(3, objectMapper.readTree(brgAfter2.getResponse().getContentAsString()).get("stok").asInt());
    }
}
