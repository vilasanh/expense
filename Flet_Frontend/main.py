import flet as ft
from flet.core.types import WEB_BROWSER

from login_page import LoginPage
from register_page import RegisterPage
from dashboard_page import DashboardPage
from transaction_page import TransactionPage

def main(page: ft.Page):
    page.title = "Flet Auth App"
    page.window_width = 800
    page.window_height = 600
    page.theme_mode = "light"

    token = page.client_storage.get("token")

    def route_change(route):
        page.views.clear()

        if page.route == "/":
            if token:
                page.go("/dashboard")
                return
            page.views.append(LoginPage(page))

        elif page.route == "/register":
            page.views.append(RegisterPage(page))

        elif page.route == "/dashboard":
            page.views.append(DashboardPage(page))

        elif page.route == "/transactions":
            page.views.append(TransactionPage(page))

        page.update()

    page.on_route_change = route_change
    page.go("/")

ft.app(target=main, view=WEB_BROWSER,port=4567)
