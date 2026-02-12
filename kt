import json
import time
import requests
from bs4 import BeautifulSoup
from selenium import webdriver
from selenium.webdriver.chrome.service import Service
from webdriver_manager.chrome import ChromeDriverManager

# Простой сбор данных с 5 страниц
all_books = []

for page in range(1, 6):
    url = f"http://books.toscrape.com/catalogue/page-{page}.html"
    print(f"Страница {page}...")
    
    response = requests.get(url)
    soup = BeautifulSoup(response.text, 'html.parser')
    
    books = soup.find_all('article', class_='product_pod')
    
    for book in books:
        title = book.find('h3').find('a')['title']
        price = book.find('p', class_='price_color').text
        stock = book.find('p', class_='instock').text.strip()
        
        all_books.append({
            'title': title,
            'price': price,
            'availability': stock
        })
    
    time.sleep(1)

# Сохраняем в JSON
with open('books.json', 'w', encoding='utf-8') as f:
    json.dump(all_books, f, ensure_ascii=False, indent=4)

print(f"Сохранено {len(all_books)} книг в books.json")

# Ищем Thirst и делаем скриншот
print("Ищем книгу Thirst...")

driver = webdriver.Chrome(service=Service(ChromeDriverManager().install()))

try:
    # Ищем на всех страницах
    found = False
    page = 1
    
    while not found and page <= 10:
        driver.get(f"http://books.toscrape.com/catalogue/page-{page}.html")
        time.sleep(2)
        
        html = driver.page_source
        soup = BeautifulSoup(html, 'html.parser')
        books = soup.find_all('article', class_='product_pod')
        
        for book in books:
            link = book.find('h3').find('a')
            title = link.get('title', '')
            
            if 'Thirst' in title:
                # Кликаем на книгу
                driver.get("http://books.toscrape.com/catalogue/" + link['href'])
                time.sleep(2)
                
                # Скриншот
                driver.save_screenshot('thirst_book.png')
                print("Скриншот сохранен как thirst_book.png")
                found = True
                break
        
        page += 1
    
    if not found:
        print("Книга Thirst не найдена")

finally:
    driver.quit()
