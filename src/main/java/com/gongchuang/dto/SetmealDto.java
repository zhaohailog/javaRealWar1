package com.gongchuang.dto;


import com.gongchuang.domain.Setmeal;
import com.gongchuang.domain.SetmealDish;
import lombok.Data;
import java.util.List;

@Data
public class SetmealDto extends Setmeal {

    private List<SetmealDish> setmealDishes;

    private String categoryName;
}
