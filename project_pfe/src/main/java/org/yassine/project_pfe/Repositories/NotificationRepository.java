package org.yassine.project_pfe.Repositories;

import org.yassine.project_pfe.Entities.Notification;
import org.yassine.project_pfe.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUser(User user);
    List<Notification> findByUserAndType(User user, String type);
    List<Notification> findByType(String type);
}
