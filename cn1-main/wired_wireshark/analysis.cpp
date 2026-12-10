#include <iostream>
#include <fstream>
#include <string>
#include <vector>
#include <map>
#include <iomanip>
#include <algorithm>
using namespace std;

vector<string> splitCSV(const string& line) {
    vector<string> values;
    string value;
    bool quoted = false;

    for (int i = 0; i < line.size(); i++) {
        char c = line[i];

        if (c == '"') {
            if (quoted && i + 1 < line.size() && line[i + 1] == '"') {
                value += '"';
                i++;
            }
            else
                quoted = !quoted;
        }
        else if (c == ',' && !quoted) {
            values.push_back(value);
            value.clear();
        }
        else
            value += c;
    }

    values.push_back(value);
    return values;
}

int main(int argc, char* argv[]) {
    string filename = argc > 1
        ? argv[1] : "cn_wireshark analysis.csv";

    ifstream file(filename);

    if (!file) {
        cout << "Cannot open file!\n";
        return 1;
    }

    string line;
    getline(file, line);

    if (!line.empty() && line.back() == '\r')
        line.pop_back();

    if (line.substr(0, 3) == "\xEF\xBB\xBF")
        line.erase(0, 3);

    vector<string> header = splitCSV(line);
    map<string, int> columns, counts;

    for (int i = 0; i < header.size(); i++)
        columns[header[i]] = i;

    if (!columns.count("No.") || !columns.count("Protocol") ||
        !columns.count("Length")) {
        cout << "Required columns missing!\n";
        return 1;
    }

    int no = columns["No."];
    int protocol = columns["Protocol"];
    int length = columns["Length"];

    int totalPackets = 0;
    long long totalBytes = 0;

    while (getline(file, line)) {
        if (!line.empty() && line.back() == '\r')
            line.pop_back();

        vector<string> row = splitCSV(line);

        if (row.size() <= max({no, protocol, length}) ||
            row[no].empty())
            continue;

        try {
            totalBytes += stoll(row[length]);
        }
        catch (...) {
            cout << "Invalid packet length!\n";
            return 1;
        }

        counts[row[protocol]]++;
        totalPackets++;
    }

    cout << "\nTotal Packets: " << totalPackets << "\n";
    cout << fixed << setprecision(2);

    cout << "\nProtocol Distribution:\n";

    for (auto entry : counts) {
        double percentage = 100.0 * entry.second / totalPackets;

        cout << entry.first << " : "
             << entry.second << " packets ("
             << percentage << "%)\n";
    }

    cout << "\nTotal Captured Bytes: " << totalBytes << "\n";

    if (totalPackets > 0)
        cout << "Average Packet Size: "
             << (double)totalBytes / totalPackets << " bytes\n";

    return 0;
}