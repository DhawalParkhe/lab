#include <iostream>
#include <string>
#include <vector>
#include <algorithm>
using namespace std;

string names[] = {
    "Unipolar NRZ",
    "Polar NRZ-L",
    "NRZ-Inverted",
    "Bipolar AMI",
    "Manchester Encoding",
    "Differential Manchester"
};

vector<int> encode(string d, int choice) {
    vector<int> v;
    int level = 1, last = -1;
    int first = 0, second = 0;

    for (char b : d) {
        switch (choice) {

            case 1:
                first = second = (b == '1') ? 1 : 0;
                break;

            case 2:
                first = second = (b == '1') ? 1 : -1;
                break;

            case 3:
                if (b == '1')
                    level = -level;
                first = second = level;
                break;

            case 4:
                if (b == '1') {
                    last = -last;
                    first = second = last;
                }
                else
                    first = second = 0;
                break;

            case 5:
                first = (b == '0') ? 1 : -1;
                second = -first;
                break;

            case 6:
                first = (b == '0') ? -level : level;
                second = -first;
                level = second;
                break;
        }

        v.push_back(first);
        v.push_back(second);
    }

    return v;
}

void draw(string d, int choice) {
    vector<int> v = encode(d, choice);

    int W = 4;
    int n = v.size();

    vector<string> g(3, string(n * W + 1, ' '));

    for (int i = 0; i <= n; i += 2)
        for (int r = 0; r < 3; r++)
            g[r][i * W] = ':';

    int prev = (choice == 3 || choice == 6) ? 1 : v[0];

    for (int i = 0; i < n; i++) {
        int r = 1 - v[i];
        int p = 1 - prev;
        int x = i * W;

        for (int j = 1; j < W; j++)
            g[r][x + j] = '_';

        if (r != p) {
            for (int k = min(r, p) + 1; k <= max(r, p); k++)
                g[k][x] = '|';
        }
        else if (i % 2 == 1)
            g[r][x] = '_';

        prev = v[i];
    }

    cout << "\n" << names[choice - 1] << "\n\n";
    cout << "     ";

    for (char b : d)
        cout << "   " << b << "    ";

    cout << "\n";

    string label[] = {" +V  ", "  0  ", " -V  "};

    for (int r = 0; r < 3; r++)
        cout << label[r] << g[r] << "\n";
}

int main() {
    string data;

    cout << "Enter binary data: ";
    cin >> data;

    if (data.empty() || data.find_first_not_of("01") != string::npos)
        return 0;

    for (int i = 1; i <= 6; i++)
        draw(data, i);

    return 0;
}