package com.footballacademy.services.admin;

import com.footballacademy.DTO.UserWithRoleDTO;
import com.footballacademy.model.AcademyInfo;
import com.footballacademy.model.ChatbotData;
import com.footballacademy.model.User;
import com.footballacademy.repository.AcademyInfoRepository;
import com.footballacademy.repository.ChatbotDataRepository;
import com.footballacademy.repository.UserRepository;
import com.footballacademy.services.roles.RoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class AdminService {

    private final UserRepository userRepository;
    private final AcademyInfoRepository academyInfoRepository;
    private final ChatbotDataRepository chatbotDataRepository;
    private final RoleService roleService;

    public AdminService(UserRepository userRepository,
                        AcademyInfoRepository academyInfoRepository,
                        ChatbotDataRepository chatbotDataRepository,
                        RoleService roleService) {
        this.userRepository = userRepository;
        this.academyInfoRepository = academyInfoRepository;
        this.chatbotDataRepository = chatbotDataRepository;
        this.roleService = roleService;
    }

    public List<User> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users != null ? users : Collections.emptyList();
    }

    public User updateUser(Long userId, User userDetails) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        user.setNom(userDetails.getNom());
        user.setDateNaiss(userDetails.getDateNaiss());
        user.setTel(userDetails.getTel());
        user.setEmail(userDetails.getEmail());

        return userRepository.save(user);
    }

    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        userRepository.delete(user);
    }

    public AcademyInfo updateAcademyInfo(AcademyInfo academyInfo) {
        List<AcademyInfo> existingInfo = academyInfoRepository.findAll();
        AcademyInfo infoToUpdate;

        if (existingInfo.isEmpty()) {
            infoToUpdate = academyInfo;
        } else {
            infoToUpdate = existingInfo.get(0);
            infoToUpdate.setNom(academyInfo.getNom());
            infoToUpdate.setDescription(academyInfo.getDescription());
            infoToUpdate.setTotalPlayers(academyInfo.getTotalPlayers());
            infoToUpdate.setTotalCoaches(academyInfo.getTotalCoaches());
            infoToUpdate.setTopPlayers(academyInfo.getTopPlayers());
            infoToUpdate.setAchievements(academyInfo.getAchievements());
            infoToUpdate.setImageUrl(academyInfo.getImageUrl());
        }

        return academyInfoRepository.save(infoToUpdate);
    }

    public ChatbotData uploadChatbotData(ChatbotData chatbotData) {
        return chatbotDataRepository.save(chatbotData);
    }

    public List<ChatbotData> getAllChatbotData() {
        List<ChatbotData> data = chatbotDataRepository.findAll();
        return data != null ? data : Collections.emptyList();
    }

    public void deleteChatbotData(Long dataId) {
        ChatbotData data = chatbotDataRepository.findById(dataId)
                .orElseThrow(() -> new RuntimeException("Chatbot data not found with id: " + dataId));
        chatbotDataRepository.delete(data);
    }

    public AcademyInfo getAcademyInfo() {
        List<AcademyInfo> info = academyInfoRepository.findAll();
        if (info.isEmpty()) {
            throw new RuntimeException("Academy info not found");
        }
        return info.get(0);
    }


    public UserWithRoleDTO getUserWithRoleEntity(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        Object roleEntity = roleService.getRoleSpecificEntity(user);

        return new UserWithRoleDTO(
                user,
                user.getMainRole().name(),
                roleEntity
        );
    }
}






