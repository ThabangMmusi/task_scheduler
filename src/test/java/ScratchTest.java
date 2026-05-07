import com.taskscheduler.services.TaskSchedulerService;
import com.taskscheduler.models.Task;

public class ScratchTest {
    public static void main(String[] args) {
        try {
            TaskSchedulerService service = new TaskSchedulerService();
            Task task = new Task("T1", "Test", 5, "2024-01-01", "Pending");
            service.addTask(task, false);
            System.out.println("Success!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
