package com.cts.riskguard.auth.user;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "rg_users", uniqueConstraints = {
		@UniqueConstraint(name = "uk_rg_users_email", columnNames = "email")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, unique = true, length = 254)
	private String email;

	@Column(nullable = false, length = 100)
	private String password;

	@Column
	private String phone;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private RiskGuardRole role;

	@Column(nullable = false)
	@Builder.Default
	private Boolean isEnabled = Boolean.FALSE;

	// Customer
	@Column
	private LocalDate dob;

	// Underwriter
	@Column
	private String department;

	@Column
	private Integer experience;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	@PrePersist
	void prePersist() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
		if (isEnabled == null) {
			isEnabled = Boolean.FALSE;
		}
	}
}
