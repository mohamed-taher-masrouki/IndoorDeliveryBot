
# Indoor Coffee App — README

> **Short description:**  
> Mobile application (Android, Java) that allows customers to select coffee from lists fetched from Firebase, choose sizes (S/M/L), view prices, scan the QR code already present on the table, and automatically send the order to Firebase.

---

## 1. Project Overview

* **Name:** Indoor Coffee App  
* **Platform:** Android (Android Studio)  
* **Language:** Java  
* **Purpose:** Allow customers to order coffee indoors — products fetched from Firebase, scan the QR code present on the table, and register the order in Firebase.

---

## 2. Features

* Coffee category list (e.g., Espresso, Latte, Cold)  
* Product list fetched from Firebase (name, description, price, image)  
* Size selection: S / M / L (affects price)  
* *Order* button → customer scans the QR code already present on their table  
* The scanned QR code identifies the table number and sends the order to Firebase  
* Orders are saved in Firebase under the `/message` node

---

## 3. Activities & Usage

### **Activity 1 — Home**
* Description: First screen displayed when the app launches.  
* Usage: Displays the welcome message, app logo, and navigation to categories.  
* Screenshot:  
![Activity 1](images/activity1.jpeg)

---

### **Activity 2 — Categories**
* Description: Shows all coffee and restaurant categories.  
* Usage: User taps on a category to view available products.  
* Screenshot:  
![Activity 2](images/activity2.jpeg)

---

### **Activity 3 — Product List**
* Description: Lists all products in the selected category.  
* Usage:  
  1. User selects a product from the list.  
  2. Navigates to the product details page.  
* Screenshot:  
![Activity 3](images/activity3.jpeg)

---

### **Activity 4 — Product Details & Order**
* Description: Displays product details: name, description, price, and size options (S/M/L).  
* Usage:  
  1. User selects the size.  
  2. Clicks *Order*.  
  3. The app asks the user to scan the QR code present on their table.  
  4. The table number from the QR code is sent to Firebase along with the order.  
* Screenshot:  
![Activity 4](images/activity4.jpeg) 

---

## 4. Firebase Integration

* Orders are stored under the `/message` node.  
* Each order includes:  
  - User ID  
  - Product category  
  - Coffee name  
  - Size (S/M/L)  
  - Table number from the QR code  
![firebase](images/firebase.png)  
![data](images/data.png)

---

## Prerequisites to run the application

To run and test the Indoor Coffee app, the user must:

1. Download or clone the complete source project.
2. Open the project in **Android Studio**.
4. Run the application on an emulator or a connected Android device.