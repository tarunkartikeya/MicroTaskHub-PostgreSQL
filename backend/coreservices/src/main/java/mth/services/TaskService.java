package mth.services;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mth.models.Task;
import mth.repository.TaskRepository;

@Service
public class TaskService {

    @Autowired
    TaskRepository taskRepository;

    // ADD TASK
    public Object addTask(Task task) {

        try {

            taskRepository.save(task);

            return Map.of(
                "code", 200,
                "message", "Task added successfully"
            );

        } catch(Exception e) {

            return Map.of(
                "code", 500,
                "message", e.getMessage()
            );
        }
    }

    // GET ALL TASKS
    public Object getAllTasks() {

        try {

            List<Task> tasks =
                    taskRepository.findAll();

            return Map.of(
                "code", 200,
                "data", tasks
            );

        } catch(Exception e) {

            return Map.of(
                "code", 500,
                "message", e.getMessage()
            );
        }
    }

    // GET TASKS ASSIGNED TO USER
    public Object getTasksByAssignedUser(String assignedUser) {

        try {

            List<Task> tasks =
                    taskRepository.findByAssignedUserIgnoreCase(assignedUser);

            return Map.of(
                "code", 200,
                "data", tasks
            );

        } catch(Exception e) {

            return Map.of(
                "code", 500,
                "message", e.getMessage()
            );
        }
    }

    // UPDATE TASK
    @Transactional
    public Object updateTask(Integer id, Task taskData) {

        try {

            Task task =
                taskRepository.findById(id).orElse(null);

            if(task == null) {

                return Map.of(
                    "code", 404,
                    "message", "Task not found"
                );
            }

            task.setTitle(taskData.getTitle());

            task.setDescription(
                    taskData.getDescription());

            task.setAssignedUser(
                    taskData.getAssignedUser());

            task.setAssignedBy(
                    taskData.getAssignedBy());

            task.setAssignedDate(
                    taskData.getAssignedDate());

            task.setAssignedTime(
                    taskData.getAssignedTime());

            task.setPriority(
                    taskData.getPriority() == null
                        ? "Medium"
                        : taskData.getPriority());

            task.setStatus(taskData.getStatus());

            Task savedTask =
                    taskRepository.save(task);

            return Map.of(
                "code", 200,
                "message", "Task updated successfully",
                "data", savedTask
            );

        } catch(Exception e) {

            return Map.of(
                "code", 500,
                "message", e.getMessage()
            );
        }
    }

    // DELETE TASK
    public Object deleteTask(Integer id) {

        try {

            taskRepository.deleteById(id);

            return Map.of(
                "code", 200,
                "message", "Task deleted successfully"
            );

        } catch(Exception e) {

            return Map.of(
                "code", 500,
                "message", e.getMessage()
            );
        }
    }
}
