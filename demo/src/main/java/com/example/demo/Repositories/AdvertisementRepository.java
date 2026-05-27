package com.example.demo.Repositories;

import com.example.demo.Models.Advertisement;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;//CRUD
import org.springframework.data.jpa.repository.Lock;//lock to prevent double access to an advertisement

import java.util.List;
import java.util.Optional;

public interface AdvertisementRepository extends JpaRepository<Advertisement, Long> {

    //last advertisement
    @Lock(LockModeType.PESSIMISTIC_WRITE)//Blocking the queue
    Optional<Advertisement> findFirstByZoneNumberAndIsActiveTrueOrderByCreationDateDesc(int zoneNumber);

    //all advertisement
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Advertisement> findAllByZoneNumberAndIsActiveTrue(int zoneNumber);
}
