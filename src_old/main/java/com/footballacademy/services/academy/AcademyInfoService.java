package com.footballacademy.services.academy;

import com.footballacademy.model.AcademyInfo;
import com.footballacademy.repository.AcademyInfoRepository;
import com.footballacademy.repository.DivisionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class AcademyInfoService {

    private final AcademyInfoRepository academyInfoRepository;
    private final DivisionRepository divisionRepository;

    public AcademyInfoService(AcademyInfoRepository academyInfoRepository,
                              DivisionRepository divisionRepository) {
        this.academyInfoRepository = academyInfoRepository;
        this.divisionRepository = divisionRepository;
    }

    /** Always return the singleton row (never null). */
    public AcademyInfo getAcademyInfo() {
        AcademyInfo info = requireSingleton();

        // Fix LazyInitializationException
        info.getDivisionsList().size();

        return info;
    }

    /** Update all editable fields. */
    public AcademyInfo updateAcademyInfo(AcademyInfo incoming) {
        AcademyInfo info = requireSingleton();

        info.setNom(incoming.getNom());
        info.setDescription(incoming.getDescription());
        info.setTotalPlayers(incoming.getTotalPlayers());
        info.setTotalCoaches(incoming.getTotalCoaches());
        info.setTopPlayers(incoming.getTopPlayers());
        info.setAchievements(incoming.getAchievements());
        info.setImageUrl(incoming.getImageUrl());

        /* CONTACT INFO */
        info.setEmail(incoming.getEmail());
        info.setPhone(incoming.getPhone());
        info.setFax(incoming.getFax());
        info.setWebsite(incoming.getWebsite());

        /* ADDRESS */
        info.setAddress(incoming.getAddress());
        info.setCity(incoming.getCity());
        info.setCountry(incoming.getCountry());
        info.setPostalCode(incoming.getPostalCode());
        info.setGoogleMapsUrl(incoming.getGoogleMapsUrl());

        /* SOCIAL MEDIA */
        info.setFacebook(incoming.getFacebook());
        info.setInstagram(incoming.getInstagram());
        info.setYoutube(incoming.getYoutube());
        info.setTiktok(incoming.getTiktok());

        /* EXTRA INFO */
        info.setFoundedYear(incoming.getFoundedYear());
        info.setSlogan(incoming.getSlogan());
        info.setMission(incoming.getMission());
        info.setVision(incoming.getVision());

        /* SUPPORT */
        info.setEmailSupport(incoming.getEmailSupport());
        info.setPhoneSupport(incoming.getPhoneSupport());

        /* DIVISIONS */
        if (incoming.getDivisionsList() != null)
            info.setDivisionsList(new ArrayList<>(incoming.getDivisionsList()));

        if (info.getDivisionsList() == null)
            info.setDivisionsList(new ArrayList<>());

        return academyInfoRepository.save(info);
    }

    /** Add a division by ID. */
    public AcademyInfo addDivision(Long divisionId) {
        if (divisionId == null || !divisionRepository.existsById(divisionId)) {
            throw new RuntimeException("Division not found: " + divisionId);
        }

        AcademyInfo info = requireSingleton();

        List<Long> ids = info.getDivisionsList();
        if (!ids.contains(divisionId)) ids.add(divisionId);

        academyInfoRepository.save(info);

        ids.size(); // lazy load fix
        return info;
    }

    /** Remove division by ID. */
    public AcademyInfo removeDivision(Long divisionId) {
        AcademyInfo info = requireSingleton();

        List<Long> ids = info.getDivisionsList();
        ids.remove(divisionId);

        academyInfoRepository.save(info);

        ids.size(); // lazy load fix
        return info;
    }

    /** Create or return singleton instance. */
    private AcademyInfo requireSingleton() {
        return academyInfoRepository.findTopByOrderByIdAsc().orElseGet(() -> {
            AcademyInfo n = new AcademyInfo();
            n.setNom("Football Academy");
            n.setDescription("");
            n.setTotalPlayers(0);
            n.setTotalCoaches(0);
            n.setTopPlayers("");
            n.setAchievements("");
            n.setImageUrl("");

            /* Default contact info */
            n.setEmail("");
            n.setPhone("");
            n.setFax("");
            n.setWebsite("");

            /* Address */
            n.setAddress("");
            n.setCity("");
            n.setCountry("");
            n.setPostalCode("");
            n.setGoogleMapsUrl("");

            /* Socials */
            n.setFacebook("");
            n.setInstagram("");
            n.setYoutube("");
            n.setTiktok("");

            /* Extra */
            n.setFoundedYear(null);
            n.setSlogan("");
            n.setMission("");
            n.setVision("");

            /* Support */
            n.setEmailSupport("");
            n.setPhoneSupport("");

            n.setDivisionsList(new ArrayList<>());

            return academyInfoRepository.save(n);
        });
    }
}






