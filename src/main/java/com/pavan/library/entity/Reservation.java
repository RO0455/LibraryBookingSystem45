package com.pavan.library.entity;
import java.time.LocalDate;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reservation 
{
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private int id;
	
	@ManyToOne
    @JoinColumn(name = "user_id")
	private Users users;
	
	@ManyToOne
    @JoinColumn(name = "book_id")
	private Books books;
	
	@NotNull
	private LocalDate issue_date;
	@NotNull
	private LocalDate return_date;
    @Pattern(regexp = "ACTIVE|RETURNED", message = "status must be ACTIVE or RETURNED")
	private String status;
}
