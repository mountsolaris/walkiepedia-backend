package com.walkspring.entities;

import com.walkspring.enums.ActivityStatus;
import com.walkspring.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "Users")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int userId;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private UserRole userRole;

    @Column(nullable = false)
    private boolean enabled;

    @Column(nullable = true)
    private Date createdAt;

    @Column(nullable = true)
    private String userImage;

    @Column(nullable = true)
    @Enumerated(value = EnumType.STRING)
    private ActivityStatus status;

    @OneToMany(mappedBy ="user")
    private List<PoiCheckin> poiCheckins;

    public User(String username, String email, String password, UserRole userRole) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.userRole = userRole;
        this.enabled = true;
    }

    //Hier werden die Berechtigungen des USers geladen WICHTIG!!! die Role ist auch eine Berechtigung
    //In diesem Beispiel ist die einzige Berechtigung die ein User hat seine Rolle man könnte es aber auch um eigene Berechtigungen erweitern
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorityList = new ArrayList<>();
        authorityList.add(new SimpleGrantedAuthority(userRole.toString()));
        return authorityList;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
