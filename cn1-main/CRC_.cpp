#include <iostream>
#include <string>
using namespace std;

string crc(string data, string polynomial) {
    int m = polynomial.length();

    for (int i = 0; i <= (int)data.length() - m; i++) {
        if (data[i] == '1') {
            for (int j = 0; j < m; j++) {
                data[i + j] = (data[i + j] == polynomial[j]) ? '0' : '1';
            }
        }
    }

    return data.substr(data.length() - m + 1);
}

int main() {
    string data, polynomial, received;

    cout << "Enter binary data: ";
    cin >> data;

    cout << "Enter generator polynomial: ";
    cin >> polynomial;

    int m = polynomial.length();

    string remainder = crc(data + string(m - 1, '0'), polynomial);
    string transmitted = data + remainder;

    cout << "\nCRC Remainder: " << remainder;
    cout << "\nTransmitted Data: " << transmitted;

    cout << "\n\nEnter Received Data: ";
    cin >> received;

    if (crc(received, polynomial).find('1') == string::npos)
        cout << "\nNo Error Detected!";
    else
        cout << "\nError Detected!";

    return 0;
}