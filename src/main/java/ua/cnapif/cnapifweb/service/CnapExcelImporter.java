package ua.cnapif.cnapifweb.service;

import ua.cnapif.cnapifweb.domain.Community;
import ua.cnapif.cnapifweb.domain.District;
import ua.cnapif.cnapifweb.domain.Location;
import ua.cnapif.cnapifweb.domain.LocationType;
import ua.cnapif.cnapifweb.domain.Settlement;
import ua.cnapif.cnapifweb.repo.CommunityRepository;
import ua.cnapif.cnapifweb.repo.DistrictRepository;
import ua.cnapif.cnapifweb.repo.LocationRepository;
import ua.cnapif.cnapifweb.repo.SettlementRepository;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.text.Normalizer;
import java.util.Locale;

@Service
public class CnapExcelImporter {

    private static final DataFormatter FORMATTER = new DataFormatter();

    private final DistrictRepository districts;
    private final CommunityRepository communities;
    private final SettlementRepository settlements;
    private final LocationRepository locations;

    public CnapExcelImporter(DistrictRepository districts,
                             CommunityRepository communities,
                             SettlementRepository settlements,
                             LocationRepository locations) {
        this.districts = districts;
        this.communities = communities;
        this.settlements = settlements;
        this.locations = locations;
    }

    public record Result(int created, int updated, int skipped) {}

    @Transactional
    public Result importFile(MultipartFile file) throws Exception {
        int created = 0, updated = 0, skipped = 0;

        try (InputStream in = file.getInputStream(); Workbook wb = new XSSFWorkbook(in)) {
            Sheet sheet = wb.getSheetAt(0);
            District fallbackDistrict = districts.findByName("Івано-Франківська область")
                    .orElseGet(() -> {
                        District d = new District();
                        d.setName("Івано-Франківська область");
                        return districts.save(d);
                    });

            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String externalId = text(row, 0);
                if (!externalId.toUpperCase(Locale.ROOT).startsWith("SN")) {
                    skipped++;
                    continue;
                }

                String name = text(row, 2);
                if (name.isBlank()) {
                    skipped++;
                    continue;
                }

                String typeRaw = text(row, 3);
                String postcode = text(row, 4);
                String communityName = cleanCommunity(text(row, 7));
                String city = dash(text(row, 8));
                String town = dash(text(row, 9));
                String village = dash(text(row, 10));
                String street = dash(text(row, 11));
                String building = dash(text(row, 12));
                String website = normalizeUrl(text(row, 14));
                String phone = normalizePhone(text(row, 15));
                String email = text(row, 16).replace(",", ".");
                boolean transport = yes(text(row, 18));
                boolean parking = yes(text(row, 19));
                boolean disabledParking = yes(text(row, 20));
                String mon = hours(text(row, 25));
                String tue = hours(text(row, 26));
                String wed = hours(text(row, 27));
                String thu = hours(text(row, 28));
                String fri = hours(text(row, 29));
                String sat = hours(text(row, 30));
                boolean passport = yes(text(row, 31));
                boolean driver = yes(text(row, 34));
                Double latitude = number(row, 39);   
Double longitude = number(row, 40);  

                String settlementName = first(city, town, village);
                String address = buildAddress(postcode, settlementName, street, building);
                String schedule = buildSchedule(mon, tue, wed, thu, fri, sat);

                final String communityFinal = communityName.isBlank() ? "Не вказано" : communityName;
                Community community = communities.findByNameAndDistrictId(communityFinal, fallbackDistrict.getId())
                        .orElseGet(() -> {
                            Community c = new Community();
                            c.setName(communityFinal);
                            c.setDistrict(fallbackDistrict);
                            return communities.save(c);
                        });

                final String settlementFinal = settlementName;
                final Community communityRef = community;
                Settlement settlement = null;
                if (!settlementFinal.isBlank()) {
                    settlement = settlements.findByNameAndCommunityId(settlementFinal, communityRef.getId())
                            .orElseGet(() -> {
                                Settlement s = new Settlement();
                                s.setName(settlementFinal);
                                s.setCommunity(communityRef);
                                return settlements.save(s);
                            });
                }

                Location loc = locations.findByExternalId(externalId).orElse(null);
                boolean isNew = loc == null;
                if (isNew) {
                    loc = new Location();
                    loc.setSlug(uniqueSlug(slugify(name)));
                }

                loc.setExternalId(externalId);
                loc.setName(name);
                loc.setType(mapType(typeRaw, name));
                loc.setDistrict(fallbackDistrict);
                loc.setCommunity(community);
                loc.setSettlement(settlement);
                loc.setAddress(address);
                loc.setPhone(phone);
                loc.setEmail(email);
                loc.setWebsite(website);
                loc.setSchedule(schedule);
                loc.setHasParking(parking);
                loc.setHasRamp(disabledParking);
                loc.setOffersPassport(passport);
                loc.setOffersDriverLicense(driver);
                loc.setPublished(true);
                if (latitude != null && longitude != null) {
    loc.setLatitude(latitude);
    loc.setLongitude(longitude);
}
                locations.save(loc);

                if (isNew) created++; else updated++;
            }
        }
        return new Result(created, updated, skipped);
    }

    private LocationType mapType(String raw, String name) {
        String t = (raw + " " + name).toLowerCase(Locale.ROOT);
        if (t.contains("старост")) return LocationType.STAROSTA;
        if (t.contains("врм") || t.contains("віддален")) return LocationType.REMOTE_WORKPLACE;
        if (t.contains("підрозділ") || t.contains("тп")) return LocationType.SUBDIVISION;
        if (t.contains("дія")) return LocationType.DIIA_CENTER;
        return LocationType.CNAP;
    }

    private String uniqueSlug(String base) {
        String slug = base.isBlank() ? "punkt" : base;
        String current = slug;
        int n = 2;
        while (locations.findBySlug(current).isPresent()) {
            current = slug + "-" + n++;
        }
        return current;
    }

    private static String buildAddress(String postcode, String place, String street, String building) {
        StringBuilder sb = new StringBuilder();
        if (!postcode.isBlank()) sb.append(postcode);
        if (!place.isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(place);
        }
        if (!street.isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(street);
        }
        if (!building.isBlank()) {
            if (!street.isBlank()) sb.append(", ");
            else if (!sb.isEmpty()) sb.append(", ");
            sb.append(building);
        }
        return sb.toString();
    }

    private static String buildSchedule(String mon, String tue, String wed, String thu, String fri, String sat) {
        return "Пн " + mon + "\nВт " + tue + "\nСр " + wed + "\nЧт " + thu + "\nПт " + fri + "\nСб " + sat;
    }

    private static String hours(String raw) {
        if (raw.isBlank() || raw.equals("-")) return "вихідний";
        return raw.replace("З ", "").replace("з ", "").replace("до", "–").trim();
    }

    private static String cleanCommunity(String name) {
        return name.replace(" територіальна громада", "")
                .replace(" громада", "")
                .trim();
    }

    private static boolean yes(String raw) {
        String v = raw.toLowerCase(Locale.ROOT);
        return v.equals("так") || v.equals("yes") || v.equals("true") || v.equals("1");
    }

    private static String dash(String raw) {
        return raw.equals("-") ? "" : raw;
    }

    private static String first(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v.replace("смт ", "").replace("с. ", "").replace("м. ", "").trim();
        }
        return "";
    }

    private static String normalizePhone(String raw) {
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() == 9) return "+380" + digits;
        if (digits.length() == 10 && digits.startsWith("0")) return "+38" + digits;
        if (digits.length() == 12 && digits.startsWith("380")) return "+" + digits;
        return raw;
    }

    private static String normalizeUrl(String raw) {
        if (raw.isBlank() || raw.equals("-") || raw.contains("@")) return "";
        if (raw.startsWith("http")) return raw;
        return "https://" + raw.replaceFirst("^https?:/+", "");
    }

    private static String slugify(String name) {
        String s = name.toLowerCase(Locale.ROOT)
                .replace("є", "ie").replace("ї", "i").replace("й", "i")
                .replace("ю", "iu").replace("я", "ia").replace("щ", "shch")
                .replace("ш", "sh").replace("ч", "ch").replace("ж", "zh")
                .replace("х", "kh").replace("ц", "ts");
        s = Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return s.isBlank() ? "punkt" : s;
    }

    private static String text(Row row, int col) {
        if (row == null || col < 0) return "";
        Cell cell = row.getCell(col);
        if (cell == null) return "";
        return FORMATTER.formatCellValue(cell).trim();
    }
    private static Double number(Row row, int index) {
    try {
        String s = text(row, index).replace(",", ".");
        if (s.isBlank()) return null;
        return Double.parseDouble(s);
    } catch (Exception e) {
        return null;
    }
}
}
