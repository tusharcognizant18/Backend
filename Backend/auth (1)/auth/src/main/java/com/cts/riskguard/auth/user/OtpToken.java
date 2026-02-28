package com.cts.riskguard.auth.user;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "otp_tokens", indexes = {
		@Index(name = "idx_otp_tokens_user_id", columnList = "user_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpToken {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false,
			foreignKey = @ForeignKey(name = "fk_otp_tokens_user"))
	private User user;

	@Column(name = "hashed_otp", nullable = false, length = 255)
	private String hashedOtp;

	@Column(name = "expiry_date", nullable = false)
	private LocalDateTime expiryDate;
}

