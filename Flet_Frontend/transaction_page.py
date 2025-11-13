from decimal import Decimal

import flet as ft
import requests
from flet import Icons

TRANSACTION_URL = "http://localhost:8080/api/transactions/all"
CREATE_TRANSACTION_URL = "http://localhost:8080/api/transactions"
CATEGORY_URL = "http://localhost:8080/api/category/all"
USER_ME_URL = "http://localhost:8080/api/user/me"


class TransactionPage(ft.View):
    def __init__(self, page: ft.Page):
        super().__init__("/transactions")
        self.page = page
        self.token = self.page.client_storage.get("token")
        self.username = self.page.client_storage.get("username")

        if not self.token:
            self.page.go("/")
            return

        # ตั้งค่า DataTable
        self.transaction_table = ft.DataTable(
            columns=[
                ft.DataColumn(ft.Text("ID")),
                ft.DataColumn(ft.Text("User")),
                ft.DataColumn(ft.Text("Category")),
                ft.DataColumn(ft.Text("Amount")),
                ft.DataColumn(ft.Text("Note")),
                ft.DataColumn(ft.Text("Actions")),
            ],
            rows=[],
        )

        # สร้าง dialog สำหรับ create transaction
        self.create_dialog = None
        self.category_dropdown = ft.Dropdown()
        self.amount_field = ft.TextField(label="Amount", width=250)
        self.note_field = ft.TextField(label="Note", width=250)

        # โหลด category list
        self.load_categories()

        self.controls = [
            ft.Column(
                [
                    ft.Text("Transactions 💰", size=24, weight="bold"),
                    ft.Row([
                        ft.ElevatedButton("⬅ Back", on_click=lambda e: self.page.go("/dashboard")),
                        ft.ElevatedButton("➕ Create", on_click=self.open_create_dialog),
                        ft.ElevatedButton("🔄 Refresh", on_click=self.load_transactions),
                    ],
                        alignment="center", spacing=10),
                    self.transaction_table
                ],
                alignment="center",
                horizontal_alignment="center",
                scroll=ft.ScrollMode.AUTO,
            )
        ]

        self.load_transactions(None)

    # โหลดหมวดหมู่จาก backend
    def load_categories(self):
        headers = {"Authorization": f"Bearer {self.token}"}
        try:
            res = requests.get(CATEGORY_URL, headers=headers)
            if res.status_code == 200:
                cats = res.json()
                self.category_dropdown.options = [
                    ft.dropdown.Option(str(c.get("id")), c.get("name", "Unknown"))
                    for c in cats
                ]
            else:
                print("Failed to load categories:", res.status_code)
        except Exception as ex:
            print("Error loading categories:", ex)

    # โหลดรายการธุรกรรมทั้งหมด
    def load_transactions(self, e):
        headers = {"Authorization": f"Bearer {self.token}"}
        try:
            res = requests.get(TRANSACTION_URL, headers=headers)
            if res.status_code == 200:
                transactions = res.json()
                self.transaction_table.rows.clear()

                for t in transactions:
                    t_id = str(t.get("id", ""))
                    user = t.get("user", {}).get("username", "-")
                    category = t.get("category", {}).get("name", "-")
                    self.transaction_table.rows.append(
                        ft.DataRow(
                            cells=[
                                ft.DataCell(ft.Text(t_id)),
                                ft.DataCell(ft.Text(user)),
                                ft.DataCell(ft.Text(category)),
                                ft.DataCell(ft.Text(str(t.get("amount", "")))),
                                ft.DataCell(ft.Text(t.get("note", ""))),
                                ft.DataCell(
                                    ft.Row([
                                        ft.IconButton(Icons.EDIT, icon_color="blue",
                                                      on_click=lambda e, id=t_id: self.edit_transaction(id)),
                                        ft.IconButton(Icons.DELETE, icon_color="red",
                                                      on_click=lambda e, id=t_id: self.delete_transaction(id)),
                                    ])
                                ),
                            ]
                        )
                    )
                self.page.update()
            else:
                self.page.snack_bar = ft.SnackBar(ft.Text("Failed to load transactions"))
                self.page.snack_bar.open = True
                self.page.update()
        except Exception as ex:
            print("Error:", ex)
            self.page.snack_bar = ft.SnackBar(ft.Text(f"Error: {ex}"))
            self.page.snack_bar.open = True
            self.page.update()

    # เปิด dialog สร้าง transaction ใหม่
    def open_create_dialog(self, e):
        # Avoid AttributeError if create_dialog is not yet initialized
        prev_open = getattr(self.create_dialog, "open", None)
        print("Open create dialog", prev_open)
        self.create_dialog = ft.AlertDialog(
            modal=True,
            title=ft.Text("Create Transaction"),
            content=ft.Column([
                ft.Text("Select Category"),
                self.category_dropdown,
                self.amount_field,
                self.note_field
            ]),
            actions=[
                ft.TextButton("Cancel", on_click=self.close_dialog),
                ft.ElevatedButton("Create", on_click=self.create_transaction)
            ], actions_alignment=ft.MainAxisAlignment.END
        )
        self.page.dialog = self.create_dialog
        self.create_dialog.open = True
        self.page.update()

    def close_dialog(self, e=None):
        if self.create_dialog:
            self.create_dialog.open = False
            self.page.update()

    # ฟังก์ชันส่งข้อมูลไป backend (POST)
    def create_transaction(self, e):
        headers = {
            "Authorization": f"Bearer {self.token}",
            "Content-Type": "application/json"
        }

        # ดึงข้อมูล user ปัจจุบันจาก backend
        user_data = {}
        try:
            res = requests.get(USER_ME_URL, headers=headers)
            if res.status_code == 200:
                user_data = res.json()
        except Exception as ex:
            print("Error fetching user info:", ex)

        category_id = self.category_dropdown.value
        amount = self.amount_field.value
        note = self.note_field.value

        # ตรวจสอบค่าก่อนส่ง
        if not category_id or not amount:
            self.page.snack_bar = ft.SnackBar(ft.Text("Please fill all required fields"))
            self.page.snack_bar.open = True
            self.page.update()
            return

        payload = {
            "user": user_data,
            "category": {"id": category_id},
            "amount": float(Decimal(amount)),
            "note": note
        }

        try:
            res = requests.post(CREATE_TRANSACTION_URL, headers=headers, json=payload)
            if res.status_code == 200 or res.status_code == 201:
                self.page.snack_bar = ft.SnackBar(ft.Text("✅ Transaction created successfully"))
                self.page.snack_bar.open = True
                self.close_dialog()
                self.load_transactions(None)
            else:
                self.page.snack_bar = ft.SnackBar(ft.Text(f"❌ Failed to create transaction ({res.status_code})"))
                self.page.snack_bar.open = True
                print(res.text)
            self.page.update()
        except Exception as ex:
            print("Error creating transaction:", ex)
            self.page.snack_bar = ft.SnackBar(ft.Text(f"Error: {ex}"))
            self.page.snack_bar.open = True
            self.page.update()

    # ยังไม่ได้ implement (คุณเพิ่มได้ทีหลัง)
    def edit_transaction(self, id):
        self.page.snack_bar = ft.SnackBar(ft.Text(f"Edit Transaction {id} Clicked"))
        self.page.snack_bar.open = True
        self.page.update()

    def delete_transaction(self, id):
        self.page.snack_bar = ft.SnackBar(ft.Text(f"Delete Transaction {id} Clicked"))
        self.page.snack_bar.open = True
        self.page.update()
