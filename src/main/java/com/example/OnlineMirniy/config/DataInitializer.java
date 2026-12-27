package com.example.OnlineMirniy.config;

import com.example.OnlineMirniy.entity.Business;
import com.example.OnlineMirniy.entity.Category;
import com.example.OnlineMirniy.entity.ServiceRequest;
import com.example.OnlineMirniy.repository.BusinessRepository;
import com.example.OnlineMirniy.repository.CategoryRepository;
import com.example.OnlineMirniy.repository.ServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final BusinessRepository businessRepository;
    private final ServiceRequestRepository requestRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            Category beauty = new Category();
            beauty.setTitle("Парикмахерские и красота");
            beauty.setIconName("ic_scissors");
            beauty.setSortOrder(1);
            beauty = categoryRepository.save(beauty);

            Category auto = new Category();
            auto.setTitle("Авто и СТО");
            auto.setIconName("ic_car");
            auto.setSortOrder(2);
            auto = categoryRepository.save(auto);

            Business barber = new Business();
            barber.setCategoryId(beauty.getId());
            barber.setName("Барбершоп и парикмахерская «Стиль»");
            barber.setDescription("Мужские, женские и детские стрижки, без записи");
            barber.setPhone("+79001112233");
            barber.setAddress("ул. Ленина, 14");
            barber.setWorkHours("10:00 - 20:00");
            barber.setTags("мужская стрижка, барбершоп, подстричься");
            barber.setFreeSlotText("Свободно сегодня в 18:00 и 19:30");
            barber.setFreeSlotUntil(LocalDateTime.now().plusHours(5));
            barber.setIsVip(true);
            barber.setIsActive(true);
            barber.setCreatedAt(LocalDateTime.now());
            businessRepository.save(barber);
        }

        if (requestRepository.count() == 0) {
            ServiceRequest rideReq = new ServiceRequest();
            rideReq.setCategoryTitle("Срочно уехать");
            rideReq.setRole("CLIENT");
            rideReq.setTitle("Мирный (от Чайки) → ст. Плесецкая");
            rideReq.setDetails("Через 20 минут к поезду, 2 человека с сумками, такси занято");
            rideReq.setContactPhone("+79005556677");
            rideReq.setDeviceId("test-device-1");
            rideReq.setCreatedAt(LocalDateTime.now());
            rideReq.setExpiresAt(LocalDateTime.now().plusHours(3));
            requestRepository.save(rideReq);

            ServiceRequest masterReq = new ServiceRequest();
            masterReq.setCategoryTitle("Авто и СТО");
            masterReq.setRole("CLIENT");
            masterReq.setTitle("Нужно прикурить машину у д. 12 по ул. Ленина");
            masterReq.setDetails("Сел аккумулятор, провода есть, отблагодарю");
            masterReq.setContactPhone("+79008889900");
            masterReq.setDeviceId("test-device-2");
            masterReq.setCreatedAt(LocalDateTime.now());
            masterReq.setExpiresAt(LocalDateTime.now().plusHours(2));
            requestRepository.save(masterReq);
        }
    }
}
