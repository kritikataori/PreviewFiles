package org.example.util;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Component
public class MockDataSeeder {

    @Value("${mock.data.root}")
    private String mockRoot;

    @PostConstruct
    public void seed() throws IOException {
        System.out.println("Seeding mock files at: " + mockRoot);

        seedD10042();
        seedD10043();
        seedD10044();
        seedD10045();

        System.out.println("Done. 4 dealers seeded.");
    }

    // D10042 — log, csv, json, dtz
    private void seedD10042() throws IOException {
        String dir = mockRoot + "/D10042";
        Files.createDirectories(Paths.get(dir));

        writeText(dir, "diagnostics.log",
                "[INFO]  2025-02-10 08:12:33 - System boot OK\n" +
                        "[INFO]  2025-02-10 08:12:35 - CAN bus initialized\n" +
                        "[WARN]  2025-02-10 09:44:12 - Sensor dropout: seat_pressure\n" +
                        "[ERROR] 2025-02-10 11:02:55 - Engine temp threshold exceeded (101C)\n" +
                        "[INFO]  2025-02-10 11:03:10 - Thermal shutdown triggered"
        );

        writeText(dir, "telemetry.csv",
                "timestamp,engine_rpm,temp_c,fuel_pct\n" +
                        "2025-01-08T08:00,1800,92,74\n" +
                        "2025-01-08T08:05,1850,93,73\n" +
                        "2025-01-08T08:10,1750,91,72\n" +
                        "2025-01-08T08:15,1900,95,70"
        );

        writeText(dir, "config.json",
                "{\n" +
                        "  \"dealer\": \"D10042\",\n" +
                        "  \"firmware\": \"v3.4.1\",\n" +
                        "  \"region\": \"NA\",\n" +
                        "  \"features\": [\"GPS\", \"AutoSteer\", \"DataSync\"],\n" +
                        "  \"lastSync\": \"2025-02-20T14:32:00Z\"\n" +
                        "}"
        );

        writeDtz(dir, "machine_data.dtz", "telemetry_raw.dat",
                "DEERE_RAW_v1\nsequence=00001\nrpm=1800\ntemp=92\nfuel=74\nspeed=12.4\nlat=41.8781\nlon=-87.6298"
        );
    }

    // D10043 — xml, txt, dat
    private void seedD10043() throws IOException {
        String dir = mockRoot + "/D10043";
        Files.createDirectories(Paths.get(dir));

        writeText(dir, "parts_manifest.xml",
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                        "<manifest dealer=\"D10043\" date=\"2025-02-22\">\n" +
                        "  <parts>\n" +
                        "    <part id=\"RE504836\" qty=\"2\" desc=\"Hydraulic filter\"/>\n" +
                        "    <part id=\"AH212625\" qty=\"1\" desc=\"Fuel filter kit\"/>\n" +
                        "    <part id=\"TCA17779\" qty=\"4\" desc=\"Blade bolt set\"/>\n" +
                        "  </parts>\n" +
                        "</manifest>"
        );

        writeText(dir, "service_report.txt",
                "Service Report — Dealer D10043\n" +
                        "================================\n" +
                        "Date       : 2025-02-15\n" +
                        "Technician : J. Martinez\n" +
                        "Machine    : John Deere 8R 410\n" +
                        "Hours      : 6,210\n\n" +
                        "Work performed:\n" +
                        "- Replaced hydraulic filter (RE504836)\n" +
                        "- Oil and fuel filter service\n" +
                        "- Checked and adjusted blade tension\n\n" +
                        "Next service due at 6,500 hours."
        );

        writeText(dir, "firmware.dat",
                "FIRMWARE_HEADER_v2\nmodel=8R410\nbuild=20250110\nchecksum=A3F2C1\nsize=2048\nregion=NA\nencoding=binary_sim"
        );
    }

    // D10044 — log, csv, oversized file to trigger 413
    private void seedD10044() throws IOException {
        String dir = mockRoot + "/D10044";
        Files.createDirectories(Paths.get(dir));

        writeText(dir, "system.log",
                "[INFO]  2025-01-30 06:00:01 - Scheduled maintenance check started\n" +
                        "[INFO]  2025-01-30 06:00:04 - All sensors nominal\n" +
                        "[WARN]  2025-01-30 14:22:11 - GPS signal lost (duration: 3s)\n" +
                        "[INFO]  2025-01-30 14:22:14 - GPS signal restored\n" +
                        "[ERROR] 2025-01-30 18:45:33 - AutoSteer disengaged unexpectedly\n" +
                        "[INFO]  2025-01-30 18:45:40 - Manual override confirmed by operator"
        );

        writeText(dir, "export.csv",
                "date,field_id,acres_covered,avg_speed,fuel_used_l\n" +
                        "2025-01-28,F001,42.3,9.2,180\n" +
                        "2025-01-29,F002,38.7,8.8,162\n" +
                        "2025-01-30,F003,50.1,9.5,210\n" +
                        "2025-01-31,F001,44.0,9.0,188"
        );

        // Oversized file — 11 MB, should return 413
        writeOversizedFile(dir, "oversized_bundle.dat", 11);
    }

    // D10045 — json, dtz, xml
    private void seedD10045() throws IOException {
        String dir = mockRoot + "/D10045";
        Files.createDirectories(Paths.get(dir));

        writeText(dir, "snapshot.json",
                "{\n" +
                        "  \"dealer\": \"D10045\",\n" +
                        "  \"snapshot\": {\n" +
                        "    \"timestamp\": \"2025-02-24T09:00:00Z\",\n" +
                        "    \"machines\": [\n" +
                        "      { \"id\": \"M001\", \"model\": \"9RX 640\", \"hours\": 3210, \"status\": \"active\" },\n" +
                        "      { \"id\": \"M002\", \"model\": \"S780\",   \"hours\": 1540, \"status\": \"idle\" },\n" +
                        "      { \"id\": \"M003\", \"model\": \"8R 280\", \"hours\": 5890, \"status\": \"maintenance\" }\n" +
                        "    ]\n" +
                        "  }\n" +
                        "}"
        );

        writeDtz(dir, "archive.dtz", "field_data.csv",
                "field_id,crop,planted_date,area_ha,yield_t\n" +
                        "F101,Corn,2024-05-01,18.4,9.2\n" +
                        "F102,Soy,2024-05-03,22.1,3.8\n" +
                        "F103,Wheat,2024-04-20,15.0,6.5"
        );

        writeText(dir, "calibration.xml",
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                        "<calibration dealer=\"D10045\" machine=\"9RX640\" date=\"2025-02-20\">\n" +
                        "  <sensors>\n" +
                        "    <sensor id=\"SPEED\" offset=\"0.02\" unit=\"m/s\"/>\n" +
                        "    <sensor id=\"TEMP\"  offset=\"-1.5\"  unit=\"celsius\"/>\n" +
                        "    <sensor id=\"FUEL\"  offset=\"0.00\"  unit=\"liters\"/>\n" +
                        "  </sensors>\n" +
                        "</calibration>"
        );
    }

    private void writeText(String dir, String filename, String content) throws IOException {
        Files.writeString(Paths.get(dir, filename), content);
    }

    private void writeDtz(String dir, String dtzFilename, String innerFilename, String innerContent) throws IOException {
        Path dtzPath = Paths.get(dir, dtzFilename);
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(dtzPath.toFile()))) {
            zos.putNextEntry(new ZipEntry(innerFilename));
            zos.write(innerContent.getBytes());
            zos.closeEntry();
        }
    }

    private void writeOversizedFile(String dir, String filename, int sizeMB) throws IOException {
        Path path = Paths.get(dir, filename);
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            String line = "OVERSIZED_MOCK_DATA - This file is intentionally large to test the 10MB preview limit.\n";
            long targetBytes = (long) sizeMB * 1024 * 1024;
            long written = 0;
            while (written < targetBytes) {
                writer.write(line);
                written += line.length();
            }
        }
    }
}
