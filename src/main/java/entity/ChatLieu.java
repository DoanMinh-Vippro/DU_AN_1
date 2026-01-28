package entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatLieu {
    private int chatLieu;       // Khóa chính (ID)
    private String tenChatLieu; // Tên chất liệu
}
