# 🐝 BeeConnect - Smart Beehive Monitoring System

![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)
![Backend](https://img.shields.io/badge/Backend-Spring%20Boot-success)
![Database](https://img.shields.io/badge/Database-MySQL-blue)
![IoT](https://img.shields.io/badge/IoT-ESP32-orange)
![AI](https://img.shields.io/badge/AI-ChatGPT-yellow)

## 📱 Overview

**BeeConnect** is an innovative IoT-powered mobile application designed to revolutionize beehive monitoring. By integrating real-time sensor data, intelligent alerts, and AI-powered recommendations, the system helps beekeepers monitor their hives remotely and respond quickly to potential issues.

### 🎯 Key Achievement
- **Reduced beehive monitoring time by 70%** compared to traditional manual inspection methods

## ✨ Features

### 📊 Real-time Monitoring
- Live temperature, humidity, and weight tracking
- GPS location tracking for hive geolocation
- Flame detection for fire safety
- Interactive graphs and historical data visualization
- Multi-hive management dashboard

### 🔔 Smart Alerts
- Instant push notifications for abnormal conditions
- SMS alerts via SIM module for critical emergencies
- Customizable threshold settings
- Critical alert system for emergency situations (fire, extreme temperatures)

### 🤖 AI-Powered Assistant
- ChatGPT integration for intelligent recommendations
- Weather-based suggestions for hive management
- Predictive insights for honey production

### 🗺️ Additional Features
- Google Maps integration for hive location tracking
- Weather API for environmental context
- User authentication and profile management
- Multi-language support (English/French)
- Remote hive tracking via GPS

## 🛠️ Tech Stack

### Mobile App
- Language: Java/Kotlin
- Architecture: MVVM
- Networking: Retrofit
- Notifications: Firebase Cloud Messaging
- Maps: Google Maps SDK

### Backend
- Framework: Spring Boot
- Database: MySQL
- Authentication: JWT
- Real-time Communication: Firebase
- API Documentation: Swagger/OpenAPI
- SMS Gateway: SIM800/900 Module

### IoT & Hardware
- Microcontroller: ESP32 (WiFi + Bluetooth)
- Sensors:
• DHT22 - Temperature & Humidity
• Load Cell + HX711 - Weight measurement
• NEO-6M GPS Module - Location tracking
• Flame Sensor - Fire detection
- Communication: SIM800/900 Module (GSM/SMS)
- Platform: PlatformIO / Arduino IDE
- Data Streaming: ThingSpeak API

### AI & External APIs
- OpenAI ChatGPT API
- OpenWeatherMap API
- Google Maps API
- Custom ML models for anomaly detection

## 📡 Sensor Specifications

| Sensor | Parameter | Range | Accuracy |
|--------|-----------|-------|----------|
| DHT22 | Temperature | -40°C to 80°C | ±0.5°C |
| DHT22 | Humidity | 0% to 100% | ±2% RH |
| Load Cell | Weight | 0-50 kg | ±0.05 kg |
| NEO-6M GPS | Location | Global | 2.5m CEP |
| Flame Sensor | Fire detection | 0-100cm | Digital output |
| SIM800L | GSM/SMS | Global | - |

---

<div align="center">

### 🐝 BeeConnect - Smart Beehive Monitoring System

Made with ❤️ for beekeepers worldwide

</div>