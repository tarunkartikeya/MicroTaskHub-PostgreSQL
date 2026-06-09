package mth.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import mth.models.Task;

@Repository
public interface TaskRepository
extends JpaRepository<Task, Integer> {

	List<Task> findByAssignedUserIgnoreCase(String assignedUser);

}
