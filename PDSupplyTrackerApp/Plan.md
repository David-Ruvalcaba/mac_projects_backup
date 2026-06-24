Android Supply Tracker App (Offline Version)
🔧 1. Project Setup

Create a new Android app using Java as the programming language.

Use Android SDK version 33+.

Set minimum SDK to 24 (Android 7.0) for wider compatibility.

Use Room for local data persistence (SQLite-based ORM).

Use Jetpack ViewModel + LiveData for state management.

Enable View Binding (not Data Binding).

Package name: com.suppliestracker.offlineapp

Target device: Phone only

🌙 2. Theme & Styling

Use a dark theme across the entire app.

Use Material3 components if available.

Primary background: #121212

Card background: #1E1E1E

Text color: #FFFFFF

Buttons: #03DAC6 or #BB86FC

Font: Use default Material font with slightly larger font size (e.g., 16sp minimum for body text).

Apply consistent spacing and padding (e.g., 16dp margin around cards).

📁 3. Project Structure

Use this package layout:

com.suppliestracker.offlineapp
│
├── data/
│   ├── SupplyItem.java          // Entity
│   ├── SupplyItemDao.java       // DAO
│   ├── AppDatabase.java         // Room database
│
├── ui/
│   ├── MainActivity.java        // Hosts all fragments
│   ├── SupplyListFragment.java  // Shows list with filters
│   ├── AddSupplyFragment.java   // Add new item
│
├── viewmodel/
│   └── SupplyViewModel.java
│
├── model/
│   └── SupplyItemFilter.java    // Used for in-memory filtering logic
│
└── utils/
    └── DateUtils.java (optional if you need formatting)

📦 4. Data Model: SupplyItem.java

Use Room annotations. Here's the full entity class:

@Entity(tableName = "supply_items")
public class SupplyItem {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    private String name;

    @NonNull
    private String type;     // Pattern: "7.5%", "2.5%", etc.

    @NonNull
    private String subType;  // Pattern: "2L", "1L", "5L/6L", etc.

    private int quantity;

    @NonNull
    private String unit;     // e.g., "bag"

    // Getters and Setters...
}

🗃 5. DAO: SupplyItemDao.java
@Dao
public interface SupplyItemDao {

    @Insert
    void insert(SupplyItem item);

    @Query("SELECT * FROM supply_items")
    LiveData<List<SupplyItem>> getAll();

    @Query("SELECT * FROM supply_items WHERE type = :type")
    LiveData<List<SupplyItem>> getByType(String type);

    @Query("SELECT * FROM supply_items WHERE subType = :subType")
    LiveData<List<SupplyItem>> getBySubType(String subType);

    @Query("SELECT * FROM supply_items WHERE type = :type AND subType = :subType")
    LiveData<List<SupplyItem>> getByTypeAndSubType(String type, String subType);
}

🧠 6. ViewModel: SupplyViewModel.java
public class SupplyViewModel extends AndroidViewModel {

    private final SupplyItemDao dao;
    private final LiveData<List<SupplyItem>> allSupplies;

    public SupplyViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        dao = db.supplyItemDao();
        allSupplies = dao.getAll();
    }

    public LiveData<List<SupplyItem>> getAllSupplies() {
        return allSupplies;
    }

    public void insert(SupplyItem item) {
        Executors.newSingleThreadExecutor().execute(() -> dao.insert(item));
    }

    public LiveData<List<SupplyItem>> getByType(String type) {
        return dao.getByType(type);
    }

    public LiveData<List<SupplyItem>> getBySubType(String subType) {
        return dao.getBySubType(subType);
    }

    public LiveData<List<SupplyItem>> getByTypeAndSubType(String type, String subType) {
        return dao.getByTypeAndSubType(type, subType);
    }
}

📱 7. UI Screens
SupplyListFragment.java

Shows all items in a RecyclerView.

Include a filter section with:

Input for type

Input for subType

Filter button to trigger filtered results

If no filter is applied, show all items.

AddSupplyFragment.java

Form fields for:

Name

Type (e.g., "7.5%")

SubType (e.g., "2L")

Quantity

Unit (default: "bag")

On submit, save using ViewModel.insert(...)

MainActivity.java

Hosts both fragments using FragmentManager.

Bottom navigation or FAB to switch between List and Add screens.

📋 8. Filter Handling

Create a SupplyItemFilter class (no need for Room):

public class SupplyItemFilter {
    private String type;
    private String subType;

    public boolean matches(SupplyItem item) {
        if (type != null && !type.equals(item.getType())) return false;
        if (subType != null && !subType.equals(item.getSubType())) return false;
        return true;
    }

    // Getters and Setters
}


Use it in the ViewModel or in-memory after retrieving all items.

💾 9. Local Storage Setup (Room)

Create AppDatabase.java:

@Database(entities = {SupplyItem.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract SupplyItemDao supplyItemDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                        AppDatabase.class, "supply_db")
                        .fallbackToDestructiveMigration()
                        .build();
                }
            }
        }
        return INSTANCE;
    }
}

🔄 10. Testing

Agent should automatically connect ViewModel → Fragment → UI

Run on an emulator or connected device.

Validate that:

New items are saved locally

Filtering works

App does not crash if filters are empty

All data persists between runs

✅ Done State

At the end of this, you should have:

A fully working offline supply tracker Android app

Clean UI with dark theme

Add + View + Filter flows

Fully functional Room DB

Ready for future features (like syncing with server if needed)
