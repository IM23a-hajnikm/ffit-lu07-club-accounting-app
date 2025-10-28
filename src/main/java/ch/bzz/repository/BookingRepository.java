package ch.bzz.repository;

import ch.bzz.data.Booking;
import ch.bzz.data.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByProject(Project project);
}


