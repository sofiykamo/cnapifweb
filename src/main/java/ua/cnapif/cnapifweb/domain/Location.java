package ua.cnapif.cnapifweb.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "locations")
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String externalId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Enumerated(EnumType.STRING)
    private LocationType type = LocationType.CNAP;

    @ManyToOne(optional = false)
    private District district;

    @ManyToOne
    private Community community;

    @ManyToOne
    private Settlement settlement;

    private String address;
    private String phone;
    private String email;
    private String website;
    private String schedule;
    private Double latitude;
    private Double longitude;
    private boolean hasParking;
    private boolean hasRamp;
    private boolean offersPassport;
    private boolean offersDriverLicense;
    private boolean published = true;

    @OneToMany(mappedBy = "location")
    private List<Employee> employees = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public LocationType getType() { return type; }
    public void setType(LocationType type) { this.type = type; }
    public District getDistrict() { return district; }
    public void setDistrict(District district) { this.district = district; }
    public Community getCommunity() { return community; }
    public void setCommunity(Community community) { this.community = community; }
    public Settlement getSettlement() { return settlement; }
    public void setSettlement(Settlement settlement) { this.settlement = settlement; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public boolean isHasParking() { return hasParking; }
    public void setHasParking(boolean hasParking) { this.hasParking = hasParking; }
    public boolean isHasRamp() { return hasRamp; }
    public void setHasRamp(boolean hasRamp) { this.hasRamp = hasRamp; }
    public boolean isOffersPassport() { return offersPassport; }
    public void setOffersPassport(boolean offersPassport) { this.offersPassport = offersPassport; }
    public boolean isOffersDriverLicense() { return offersDriverLicense; }
    public void setOffersDriverLicense(boolean offersDriverLicense) { this.offersDriverLicense = offersDriverLicense; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }
    public List<Employee> getEmployees() { return employees; }
    public void setEmployees(List<Employee> employees) { this.employees = employees; }
}