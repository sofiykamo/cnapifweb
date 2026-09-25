package ua.cnapif.cnapifweb.domain;

import jakarta.persistence.*;

@Entity
public class Settlement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(optional = false)
    private Community community;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Community getCommunity() { return community; }
    public void setCommunity(Community community) { this.community = community; }
}