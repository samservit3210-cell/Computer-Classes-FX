import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Random;

class Computer {
    String Type;
    int RAM;
    int Capacity;
    double FailProbability;
    boolean Broken;
    static int TotalComputers = 0;

    public Computer(String Type, int RAM, int Capacity, double FailProbability) {
        this.Type = Type;
        this.RAM = RAM;
        this.Capacity = Capacity;
        this.FailProbability = FailProbability;
        this.Broken = false;
        TotalComputers++;
    }

    public String getInfo() {
        return Type + ", " + RAM + "GB, " + Capacity + "GB, сбой " + FailProbability;
    }
}

class Display {
    int MaxResolution;

    public Display(int MaxResolution) {
        this.MaxResolution = MaxResolution;
    }

    public String getInfo() {
        return MaxResolution + "p";
    }
}

class Workstation extends Computer {
    Display WorkstationDisplay;
    String ClassName;
    boolean Free;
    static int TotalWorkstations = 0;
    static int FreeWorkstations = 0;
    static int BrokenWorkstations = 0;

    public Workstation(String Type, int RAM, int Capacity, double FailProbability, int Resolution, String ClassName) {
        super(Type, RAM, Capacity, FailProbability);
        this.WorkstationDisplay = new Display(Resolution);
        this.ClassName = ClassName;
        this.Free = true;
        TotalWorkstations++;
        FreeWorkstations++;
    }

    public String getInfo() {
        if (Free) {
            return "Компьютер " + Type + ", " + RAM + "GB, " + WorkstationDisplay.getInfo() + ", класс " + ClassName + " (свободен)";
        } else {
            return "Компьютер " + Type + ", " + RAM + "GB, " + WorkstationDisplay.getInfo() + ", класс " + ClassName + " (занят)";
        }
    }

    int getResolution() {
        return WorkstationDisplay.MaxResolution;
    }
}

class Server extends Computer {
    boolean HasSUDB;
    boolean HasGIS;
    boolean HasReservation;
    boolean FailedComputer;
    static int TotalServers = 0;
    static int ServersWithSUDB = 0;
    static int ServersWithGIS = 0;
    static int ReservationSurvivedCount = 0;
    static int CrashedServers = 0;
    static int BrokenServers = 0;

    public Server(String Type, int RAM, int Capacity, double FailProbability, boolean HasSUDB, boolean HasGIS, boolean HasReservation) {
        super(Type, RAM, Capacity, FailProbability);
        this.HasSUDB = HasSUDB;
        this.HasGIS = HasGIS;
        this.HasReservation = HasReservation;
        this.FailedComputer = false;
        TotalServers++;
        if (HasSUDB) ServersWithSUDB++;
        if (HasGIS) ServersWithGIS++;
    }

    public String getInfo() {
        String SUDBText = HasSUDB ? "да" : "нет";
        String GISText = HasGIS ? "да" : "нет";
        String reservationText = HasReservation ? ", резерв: есть" : ", резерв: нет";

        if (Broken) {
            return "Сервер " + Type + ", СУБД: " + SUDBText + ", ГИС: " + GISText + reservationText + " (сломан)";
        } else if (FailedComputer) {
            return "Сервер " + Type + ", СУБД: " + SUDBText + ", ГИС: " + GISText + reservationText + " (был сбой, но работает)";
        } else {
            return "Сервер " + Type + ", СУБД: " + SUDBText + ", ГИС: " + GISText + reservationText;
        }
    }

    public void HandlingCrash() {
        CrashedServers++;
        if (HasReservation && FailedComputer == false) {
            FailedComputer = true;
            ReservationSurvivedCount++;
            System.out.println(Type + " выжил после сбоя (резерв)");
        } else {
            FailedComputer = true;
            Broken = true;
            BrokenServers++;
            System.out.println(Type + " сломался (нет резерва)");
        }
    }
}

class ComputerClass {
    String Name;
    Server[] ServersList = new Server[5];
    Workstation[] WorkstationsList = new Workstation[10];
    int ServersCount = 0;
    int WorkstationsCount = 0;
    static int TotalClasses = 0;

    public ComputerClass(String Name) {
        this.Name = Name;
        TotalClasses++;
    }

    void addServer(Server server) {
        ServersList[ServersCount] = server;
        ServersCount++;
    }

    void addWorkstation(Workstation workstation) {
        WorkstationsList[WorkstationsCount] = workstation;
        WorkstationsCount++;
    }

    Workstation getFreeWorkstation() {
        for (int i = 0; i < WorkstationsCount; i++) {
            if (WorkstationsList[i].Broken == false && WorkstationsList[i].Free == true) {
                return WorkstationsList[i];
            }
        }
        return null;
    }

    int getAliveServersCount() {
        int count = 0;
        for (int i = 0; i < ServersCount; i++) {
            if (ServersList[i].Broken == false) {
                count++;
            }
        }
        return count;
    }

    boolean HasSUDB() {
        for (int i = 0; i < ServersCount; i++) {
            if (ServersList[i].Broken == false && ServersList[i].HasSUDB == true) {
                return true;
            }
        }
        return false;
    }

    boolean HasGIS() {
        for (int i = 0; i < ServersCount; i++) {
            if (ServersList[i].Broken == false && ServersList[i].HasGIS == true) {
                return true;
            }
        }
        return false;
    }

    boolean isOperational() {
        for (int i = 0; i < ServersCount; i++) {
            if (ServersList[i].Broken == false) {
                return true;
            }
        }
        return false;
    }

    int getFreeWorkstationsCount() {
        int FreeCount = 0;
        for (int i = 0; i < WorkstationsCount; i++) {
            if (WorkstationsList[i].Broken == false && WorkstationsList[i].Free == true) {
                FreeCount++;
            }
        }
        return FreeCount;
    }

    void RemoveWorkstation(Workstation workstation) {
        for (int i = 0; i < WorkstationsCount; i++) {
            if (WorkstationsList[i] == workstation) {
                for (int j = i; j < WorkstationsCount - 1; j++) {
                    WorkstationsList[j] = WorkstationsList[j + 1];
                }
                WorkstationsList[WorkstationsCount - 1] = null;
                WorkstationsCount--;
                break;
            }
        }
    }

    void AddWorkstationBack(Workstation workstation) {
        WorkstationsList[WorkstationsCount] = workstation;
        WorkstationsCount++;
    }

    String getInfo() {
        return "Класс " + Name + ": Серверов = " + ServersCount + " (рабочих = " + getAliveServersCount() + "), Компьютеров = " + WorkstationsCount;
    }
}

class User {
    String Name;
    boolean NeedSUDB;
    boolean NeedGIS;
    int LoginAttempts;
    int WorkMinutes;
    static int TotalUsers = 0;
    static int TotalLoginAttempts = 0;
    static int TotalWorkMinutes = 0;

    public User(String Name, boolean NeedSUDB, boolean NeedGIS) {
        this.Name = Name;
        this.NeedSUDB = NeedSUDB;
        this.NeedGIS = NeedGIS;
        this.LoginAttempts = 0;
        this.WorkMinutes = 0;
        TotalUsers++;
    }

    boolean TryLogin(ComputerClass[] computerClasses, Random rand) {
        int attemptsCount = rand.nextInt(3) + 1;

        for (int attempt = 1; attempt <= attemptsCount; attempt++) {
            for (int i = computerClasses.length - 1; i > 0; i--) {
                int j = rand.nextInt(i + 1);
                ComputerClass temp = computerClasses[i];
                computerClasses[i] = computerClasses[j];
                computerClasses[j] = temp;
            }

            for (int i = 0; i < computerClasses.length; i++) {
                if (computerClasses[i].isOperational() == false) continue;
                if (NeedSUDB == true && computerClasses[i].HasSUDB() == false) continue;
                if (NeedGIS == true && computerClasses[i].HasGIS() == false) continue;

                Workstation freeWorkstation = computerClasses[i].getFreeWorkstation();
                if (freeWorkstation != null) {
                    freeWorkstation.Free = false;
                    Workstation.FreeWorkstations--;
                    LoginAttempts = attemptsCount;
                    TotalLoginAttempts += attemptsCount;
                    System.out.println(Name + " зашёл в класс " + computerClasses[i].Name + " со " + attemptsCount + "-й попытки");
                    return true;
                }
            }
        }

        for (int i = 0; i < computerClasses.length; i++) {
            if (computerClasses[i].isOperational() == false) continue;
            if (NeedSUDB == true && computerClasses[i].HasSUDB() == false) continue;
            if (NeedGIS == true && computerClasses[i].HasGIS() == false) continue;

            Workstation freeWorkstation = computerClasses[i].getFreeWorkstation();
            if (freeWorkstation != null) {
                freeWorkstation.Free = false;
                Workstation.FreeWorkstations--;
                LoginAttempts = 3;
                TotalLoginAttempts += 3;
                System.out.println(Name + " зашёл в класс " + computerClasses[i].Name + " с 3-й попытки");
                return true;
            }
        }
        System.out.println(Name + " не смог зайти (нет подходящего класса)");
        return false;
    }

    void setWorkTime(int minutes) {
        this.WorkMinutes = minutes;
        TotalWorkMinutes += minutes;
    }
}

class RepairShop {
    String Name;
    int BrokenWorkstationsCount;
    int RepairedWorkstationsCount;
    static int TotalWorkstationRepairs = 0;

    public RepairShop(String Name) {
        this.Name = Name;
        this.BrokenWorkstationsCount = 0;
        this.RepairedWorkstationsCount = 0;
    }

    void TakeBrokenWorkstation(Workstation workstation) {
        if (workstation.Broken == true) {
            BrokenWorkstationsCount++;
            System.out.println(workstation.Type + " отправлен в ремонт в " + Name);
        }
    }

    Workstation RepairWorkstation(Workstation workstation) {
        if (workstation.Broken == true) {
            workstation.Broken = false;
            workstation.Free = true;
            BrokenWorkstationsCount--;
            RepairedWorkstationsCount++;
            TotalWorkstationRepairs++;
            System.out.println(workstation.Type + " отремонтирован в " + Name);
            return workstation;
        }
        return workstation;
    }

    String getInfo() {
        return "Мастерская " + Name + ": компьютеров отремонтировано = " + RepairedWorkstationsCount;
    }
}

class Admin {
    String Name;

    public Admin(String Name) {
        this.Name = Name;
    }

    void TakeWorkstationForRepair(Workstation workstation, ComputerClass fromClass, RepairShop repairShop) {
        if (workstation.Broken == true) {
            fromClass.RemoveWorkstation(workstation);
            Workstation.TotalWorkstations--;
            Workstation.BrokenWorkstations--;
            System.out.println(Name + " забрал " + workstation.Type + " из класса " + fromClass.Name + " для ремонта");
            repairShop.TakeBrokenWorkstation(workstation);
        }
    }

    void ReturnRepairedWorkstation(Workstation workstation, ComputerClass toClass, RepairShop repairShop) {
        Workstation repairedWorkstation = repairShop.RepairWorkstation(workstation);
        toClass.AddWorkstationBack(repairedWorkstation);
        Workstation.TotalWorkstations++;
        if (repairedWorkstation.Broken == false && repairedWorkstation.Free == true) {
            Workstation.FreeWorkstations++;
        }
        System.out.println(Name + " вернул " + repairedWorkstation.Type + " в класс " + toClass.Name);
    }

    String getInfo() {
        return "Администратор: " + Name;
    }
}

public class ComputerClassesFX extends Application {

    private TextArea outputArea;
    private Random random = new Random();

    private RepairShop repairShop;
    private Admin admin;
    private Server server1, server2, server3;
    private Workstation workstation1, workstation2, workstation3, workstation4, workstation5;
    private ComputerClass classA, classB;
    private User user1, user2, user3, user4;

    public void start(Stage primaryStage) {
        primaryStage.setTitle("Компьютерные классы");

        BorderPane root = new BorderPane();

        Label titleLabel = new Label("|Компьютерные классы|");
        titleLabel.setFont(new Font(24));
        titleLabel.setAlignment(Pos.CENTER);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);
        root.setTop(titleLabel);

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setFont(Font.font("Консоль", 14));

        VBox buttonPanel = new VBox(10);
        buttonPanel.setPadding(new Insets(10));
        buttonPanel.setAlignment(Pos.TOP_CENTER);

        Button runButton = new Button("Запустить симуляцию");
        runButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px;");
        runButton.setPrefWidth(200);
        runButton.setOnAction(e -> runSimulation());

        Button clearButton = new Button("Очистить");
        clearButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-size: 14px;");
        clearButton.setPrefWidth(200);
        clearButton.setOnAction(e -> outputArea.clear());

        buttonPanel.getChildren().addAll(runButton, clearButton);

        root.setLeft(buttonPanel);
        root.setCenter(outputArea);
        BorderPane.setMargin(outputArea, new Insets(10));

        createObjects();

        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void createObjects() {
        repairShop = new RepairShop("Сервисный центр");
        admin = new Admin("Алексей Леонидович");

        server1 = new Server("Intel", 32, 1000, 0.2, true, false, true);
        server2 = new Server("AMD", 64, 2000, 0.15, true, true, false);
        server3 = new Server("Intel", 16, 500, 0.10, false, true, true);

        workstation1 = new Workstation("i5", 8, 256, 0.02, 1920, "A");
        workstation2 = new Workstation("i7", 16, 512, 0.01, 3840, "A");
        workstation3 = new Workstation("Ryzen", 8, 256, 0.02, 1920, "B");
        workstation4 = new Workstation("i5", 8, 256, 0.02, 1920, "B");
        workstation5 = new Workstation("i9", 32, 1024, 0.05, 3840, "A");

        classA = new ComputerClass("A");
        classB = new ComputerClass("B");

        classA.addServer(server1);
        classA.addServer(server2);
        classA.addWorkstation(workstation1);
        classA.addWorkstation(workstation2);
        classA.addWorkstation(workstation5);

        classB.addServer(server2);
        classB.addServer(server3);
        classB.addWorkstation(workstation3);
        classB.addWorkstation(workstation4);

        user1 = new User("Иван", true, false);
        user2 = new User("Алиса", false, true);
        user3 = new User("Виктор", true, true);
        user4 = new User("Арина", false, false);
    }

    private void runSimulation() {
        Platform.runLater(() -> outputArea.clear());

        resetObjects();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream old = System.out;
        PrintStream capturingStream = new PrintStream(baos);
        System.setOut(capturingStream);

        System.out.println("|Компьютерные классы|");
        System.out.println();

        System.out.println("|Сбои серверов|");
        if (random.nextDouble() < server1.FailProbability) server1.HandlingCrash();
        if (random.nextDouble() < server2.FailProbability) server2.HandlingCrash();
        if (random.nextDouble() < server3.FailProbability) server3.HandlingCrash();
        System.out.println();

        System.out.println("|Поломки компьютеров|");
        checkBroken(workstation1);
        checkBroken(workstation2);
        checkBroken(workstation3);
        checkBroken(workstation4);
        checkBroken(workstation5);
        System.out.println();

        boolean needRepair = false;
        if (workstation1.Broken) { needRepair = true; }
        if (workstation2.Broken) { needRepair = true; }
        if (workstation3.Broken) { needRepair = true; }
        if (workstation4.Broken) { needRepair = true; }
        if (workstation5.Broken) { needRepair = true; }

        if (needRepair) {
            System.out.println("|Ремонт компьютеров|");
            repairIfBroken(workstation1, classA);
            repairIfBroken(workstation2, classA);
            repairIfBroken(workstation3, classB);
            repairIfBroken(workstation4, classB);
            repairIfBroken(workstation5, classA);
            System.out.println();
        }

        System.out.println("|Вход пользователей|");
        ComputerClass[] classes = {classA, classB};
        user1.TryLogin(classes, random);
        user2.TryLogin(classes, random);
        user3.TryLogin(classes, random);
        user4.TryLogin(classes, random);
        System.out.println();

        if (user1.LoginAttempts > 0) user1.setWorkTime(random.nextInt(60) + 20);
        if (user2.LoginAttempts > 0) user2.setWorkTime(random.nextInt(60) + 20);
        if (user3.LoginAttempts > 0) user3.setWorkTime(random.nextInt(60) + 20);
        if (user4.LoginAttempts > 0) user4.setWorkTime(random.nextInt(60) + 20);

        System.setOut(old);
        String output = baos.toString();

        Platform.runLater(() -> {
            outputArea.appendText(output);
        });

        showStatistics();
    }

    private void checkBroken(Workstation w) {
        if (random.nextDouble() < w.FailProbability) {
            w.Broken = true;
            Workstation.BrokenWorkstations++;
            Workstation.FreeWorkstations--;
            System.out.println(w.Type + " сломался");
        }
    }

    private void repairIfBroken(Workstation w, ComputerClass c) {
        if (w.Broken) {
            admin.TakeWorkstationForRepair(w, c, repairShop);
            admin.ReturnRepairedWorkstation(w, c, repairShop);
        }
    }

    private void resetObjects() {
        Computer.TotalComputers = 8;
        Workstation.TotalWorkstations = 5;
        Workstation.FreeWorkstations = 5;
        Workstation.BrokenWorkstations = 0;
        Server.TotalServers = 3;
        Server.ServersWithSUDB = 2;
        Server.ServersWithGIS = 2;
        Server.ReservationSurvivedCount = 0;
        Server.CrashedServers = 0;
        Server.BrokenServers = 0;
        User.TotalUsers = 4;
        User.TotalLoginAttempts = 0;
        User.TotalWorkMinutes = 0;
        RepairShop.TotalWorkstationRepairs = 0;

        server1.Broken = false; server1.FailedComputer = false;
        server2.Broken = false; server2.FailedComputer = false;
        server3.Broken = false; server3.FailedComputer = false;

        workstation1.Broken = false; workstation1.Free = true;
        workstation2.Broken = false; workstation2.Free = true;
        workstation3.Broken = false; workstation3.Free = true;
        workstation4.Broken = false; workstation4.Free = true;
        workstation5.Broken = false; workstation5.Free = true;

        user1.LoginAttempts = 0; user1.WorkMinutes = 0;
        user2.LoginAttempts = 0; user2.WorkMinutes = 0;
        user3.LoginAttempts = 0; user3.WorkMinutes = 0;
        user4.LoginAttempts = 0; user4.WorkMinutes = 0;

        Workstation.FreeWorkstations = 5;
    }

    private void showStatistics() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream old = System.out;
        PrintStream capturingStream = new PrintStream(baos);
        System.setOut(capturingStream);

        int count1920 = 0, count3840 = 0;
        if (workstation1.Broken == false) {
            if (workstation1.getResolution() == 1920) count1920++;
            else count3840++;
        }
        if (workstation2.Broken == false) {
            if (workstation2.getResolution() == 1920) count1920++;
            else count3840++;
        }
        if (workstation3.Broken == false) {
            if (workstation3.getResolution() == 1920) count1920++;
            else count3840++;
        }
        if (workstation4.Broken == false) {
            if (workstation4.getResolution() == 1920) count1920++;
            else count3840++;
        }
        if (workstation5.Broken == false) {
            if (workstation5.getResolution() == 1920) count1920++;
            else count3840++;
        }

        System.out.println("1. Всего компьютеров: " + (Workstation.TotalWorkstations - Workstation.BrokenWorkstations));
        System.out.println("   С разрешением 1920p: " + count1920);
        System.out.println("   С разрешением 3840p: " + count3840);

        System.out.println();
        System.out.println("2. Серверы в классах:");
        System.out.println("   Класс A: " + classA.ServersCount + " шт (рабочих = " + classA.getAliveServersCount() + "), СУБД = " + (classA.HasSUDB() ? "есть" : "нет") + ", ГИС = " + (classA.HasGIS() ? "есть" : "нет"));
        System.out.println("   Класс B: " + classB.ServersCount + " шт (рабочих = " + classB.getAliveServersCount() + "), СУБД = " + (classB.HasSUDB() ? "есть" : "нет") + ", ГИС = " + (classB.HasGIS() ? "есть" : "нет"));

        System.out.println();
        System.out.println("3. Всего свободных компьютеров: " + Workstation.FreeWorkstations + ", в классе A: " + classA.getFreeWorkstationsCount() + ", в B: " + classB.getFreeWorkstationsCount());

        System.out.println();
        System.out.println("4. Всего неисправно: компьютеров = " + Workstation.BrokenWorkstations + ", серверов = " + Server.BrokenServers);

        System.out.println();
        System.out.println("5. Серверы с резервированием после сбоя: " + Server.ReservationSurvivedCount);

        System.out.println();
        System.out.println("6. Время работы пользователей:");
        System.out.println("   " + user1.Name + ": " + user1.WorkMinutes + " мин");
        System.out.println("   " + user2.Name + ": " + user2.WorkMinutes + " мин");
        System.out.println("   " + user3.Name + ": " + user3.WorkMinutes + " мин");
        System.out.println("   " + user4.Name + ": " + user4.WorkMinutes + " мин");

        int usersLogged = 0;
        if (user1.LoginAttempts > 0) usersLogged++;
        if (user2.LoginAttempts > 0) usersLogged++;
        if (user3.LoginAttempts > 0) usersLogged++;
        if (user4.LoginAttempts > 0) usersLogged++;
        if (usersLogged > 0) {
            System.out.println("   Среднее (только зашедшие): " + (User.TotalWorkMinutes / usersLogged) + " мин");
        }

        System.out.println();
        System.out.println("7. Попытки входа:");
        System.out.println("   " + user1.Name + ": " + user1.LoginAttempts + " попытки");
        System.out.println("   " + user2.Name + ": " + user2.LoginAttempts + " попытки");
        System.out.println("   " + user3.Name + ": " + user3.LoginAttempts + " попытки");
        System.out.println("   " + user4.Name + ": " + user4.LoginAttempts + " попытки");

        int attemptsSum = 0, usersWithAttempts = 0;
        if (user1.LoginAttempts > 0) { usersWithAttempts++; attemptsSum += user1.LoginAttempts; }
        if (user2.LoginAttempts > 0) { usersWithAttempts++; attemptsSum += user2.LoginAttempts; }
        if (user3.LoginAttempts > 0) { usersWithAttempts++; attemptsSum += user3.LoginAttempts; }
        if (user4.LoginAttempts > 0) { usersWithAttempts++; attemptsSum += user4.LoginAttempts; }
        if (usersWithAttempts > 0) {
            System.out.println("   Среднее (только зашедшие): " + (double)attemptsSum / usersWithAttempts);
        }

        System.out.println();
        System.out.println("|Серверы|");
        System.out.println(server1.getInfo());
        System.out.println(server2.getInfo());
        System.out.println(server3.getInfo());

        System.out.println();
        System.out.println("|Компьютеры|");
        System.out.println(workstation1.getInfo());
        System.out.println(workstation2.getInfo());
        System.out.println(workstation3.getInfo());
        System.out.println(workstation4.getInfo());
        System.out.println(workstation5.getInfo());

        System.out.println();
        System.out.println("|Вспомогательные элементы|");
        System.out.println(repairShop.getInfo());
        System.out.println(admin.getInfo());

        System.out.println();
        System.out.println("|Вся статистика|");
        System.out.println("Всего компьютеров: " + Computer.TotalComputers);
        System.out.println("Серверов: " + Server.TotalServers + " (СУБД: " + Server.ServersWithSUDB + ", ГИС: " + Server.ServersWithGIS + ")");
        System.out.println("Компьютеров: " + Workstation.TotalWorkstations);
        System.out.println("Классов: " + ComputerClass.TotalClasses);
        System.out.println("Пользователей: " + User.TotalUsers);
        System.out.println("Всего отремонтировано компьютеров: " + RepairShop.TotalWorkstationRepairs);
        System.out.println("Всего сбоев у серверов: " + Server.CrashedServers);

        System.setOut(old);

        String output = baos.toString();
        Platform.runLater(() -> {
            outputArea.appendText(output);
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}