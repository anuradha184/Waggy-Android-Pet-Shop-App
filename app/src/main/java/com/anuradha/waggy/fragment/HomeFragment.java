package com.anuradha.waggy.fragment;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.anuradha.waggy.R;
import com.anuradha.waggy.adapter.CategoryAdapter;
import com.anuradha.waggy.adapter.FeaturedItemAdapter;
import com.anuradha.waggy.databinding.FragmentHomeBinding;
import com.anuradha.waggy.model.Category;
import com.anuradha.waggy.model.Product;
import com.anuradha.waggy.model.SpecialMenu;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private List<Category> categoryList = new ArrayList<>();
    private List<SpecialMenu> featuredList = new ArrayList<>();
    private CategoryAdapter categoryAdapter;
    private FeaturedItemAdapter featuredItemAdapter;
    private FirebaseFirestore db;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private float lastX, lastY, lastZ;
    private long lastTime = 0;
    private long lastShakeTime = 0;
    private static final long SHAKE_COOLDOWN_MS = 1200;
    private static final float SHAKE_THRESHOLD = 800;


    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {

        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        return binding.getRoot();

    }

    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (isAdded() && getActivity() != null) {
            getActivity().findViewById(R.id.home_toolbar).setVisibility(View.VISIBLE);
        }


        loadCategories();
        loadSpecialMenuItems();


        sensorManager = (SensorManager) requireContext().getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }


        binding.homeSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (featuredProducts.isEmpty()) return;
                String searchText = s.toString();
                scrollToSearch(searchText);
            }
        });
    }

    private void scrollToSearch(String searchText) {

        if (featuredList.isEmpty()) return;
        if (searchText == null || searchText.trim().isEmpty()) return;
        if (searchText.trim().length() < 2) return;

        searchText = searchText.toLowerCase();

        for (int i = 0; i < featuredList.size(); i++) {
            SpecialMenu item = featuredList.get(i);

            String productId = item.getProduct_doc_id();
            if (productId == null) continue;

            Product product = featuredProducts.get(productId);
            if (product == null || product.getName() == null) continue;

            if (product.getName().toLowerCase().contains(searchText)) {
                int position = i;

                binding.homeFeaturedList.scrollToPosition(position);

                binding.homeFeaturedList.post(() -> {
                    RecyclerView.ViewHolder holder =
                            binding.homeFeaturedList.findViewHolderForAdapterPosition(position);

                    if (holder != null) {
                        int y = binding.homeFeaturedList.getTop() + holder.itemView.getTop();
                        binding.homeNestedScroll.smoothScrollTo(0, y);
                    }
                });
                return;
            }else{
                Toast.makeText(getContext(), "No product found", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private Map<String, Product> featuredProducts = new HashMap<>();

    private void loadProduct() {
        if (featuredList.size() > 0) {

            List<String> pids =  new ArrayList<>();
            pids.clear();
            featuredList.forEach(specialMenu -> {
                pids.add(specialMenu.getProduct_doc_id());
            });


            db.collection("products")
                    .whereIn(FieldPath.documentId(), pids)
                    .get()
                    .addOnSuccessListener(qds -> {

                        if (qds == null || qds.isEmpty()) return;

                        featuredProducts.clear();
                        qds.forEach(qds2 -> {
                            Product product = qds2.toObject(Product.class);
                            if (product != null) {
                                featuredProducts.put(qds2.getId(), product);
                            }
                        });

                    });
        }


    }

    private final SensorEventListener shakeListener = new SensorEventListener() {
        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {

        }

        @Override
        public void onSensorChanged(SensorEvent event) {
            long currentTime = System.currentTimeMillis();

            if ((currentTime - lastTime) > 100) {
                long diffTime = currentTime - lastTime;
                lastTime = currentTime;

                float x = event.values[0];
                float y = event.values[1];
                float z = event.values[2];

                float speed = Math.abs(x + y + z - lastX - lastY - lastZ) / diffTime * 10000;

                if (speed > SHAKE_THRESHOLD && (currentTime - lastShakeTime) > SHAKE_COOLDOWN_MS) {
                    lastShakeTime = currentTime;
                    onShakeDetected();
                }

                lastX = x;
                lastY = y;
                lastZ = z;
            }
        }
    };

    private void onShakeDetected() {
        binding.homeLoadingContainer.setVisibility(View.VISIBLE);

        loadCategories();
        loadSpecialMenuItems();
        Toast.makeText(requireContext(), "Reloading!", Toast.LENGTH_SHORT).show();
    }


    private void loadCategories() {
        binding.homeCategoryList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        db.collection("categories").orderBy("id").get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    if (task.getResult() != null) {
                        categoryList.clear();
                        categoryList = task.getResult().toObjects(Category.class);

                        categoryAdapter = new CategoryAdapter(categoryList, new CategoryAdapter.OnCategoryClickListener() {
                            @Override
                            public void onCategoryClick(int position) {
                                if (isAdded() && getActivity() != null) {

                                    Bundle bundle = new Bundle();
                                    bundle.putInt("position", position);
                                    CategoryFragment categoryFragment = new CategoryFragment();
                                    categoryFragment.setArguments(bundle);
                                    getParentFragmentManager().beginTransaction().replace(R.id.fragment_container, categoryFragment).addToBackStack(null).commit();
                                    BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                                    bottomNav.setSelectedItemId(R.id.bottom_nav_category);

                                }
                            }
                        });
                        binding.homeCategoryList.setAdapter(categoryAdapter);

                    }
                }
            }
        });
    }


    private void loadSpecialMenuItems() {
        featuredList.clear();

        binding.homeFeaturedList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        db.collection("special-menu").get().addOnSuccessListener(qds -> {
            if (qds == null || qds.isEmpty()) return;

            if (binding.homeLoadingContainer.getVisibility() == View.VISIBLE) {
                binding.homeLoadingContainer.setVisibility(View.GONE);
            }

            featuredList.clear();
            featuredList.addAll(qds.toObjects(SpecialMenu.class));
            featuredItemAdapter = new FeaturedItemAdapter(featuredList, product -> {
                Bundle bundle = new Bundle();
                bundle.putString("productId", product.getId());

                SingleProductViewFragment singleProductViewFragment = new SingleProductViewFragment();
                singleProductViewFragment.setArguments(bundle);

                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, singleProductViewFragment)
                        .addToBackStack(null)
                        .commit();
            });
            binding.homeFeaturedList.setAdapter(featuredItemAdapter);
            if (binding.homeLoadingContainer.getVisibility() == View.VISIBLE) {
                binding.homeLoadingContainer.setVisibility(View.GONE);
            }

            loadProduct();
        });

    }


    @Override
    public void onResume() {
        super.onResume();

        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(shakeListener, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }


    @Override
    public void onPause() {
        super.onPause();

        if (sensorManager != null) {
            sensorManager.unregisterListener(shakeListener);
        }
    }

}