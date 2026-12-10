#include <iostream>
#include <string>
using namespace std;

int main()
{
    string data;
    cout << "Enter data bits: ";
    cin >> data;

    int m = data.size(), r = 0;

    while ((1 << r) < m + r + 1)
        r++;

    int n = m + r;
    string code(n + 1, '0');

    // SENDER SIDE
    int j = m - 1, parity = 0;

    for (int i = 1; i <= n; i++)
    {
        if ((i & (i - 1)) != 0)
        {
            code[i] = data[j--];

            if (code[i] == '1')
                parity ^= i;
        }
    }

    // Set parity bits
    for (int i = 1; i <= n; i *= 2)
    {
        if (parity & i)
            code[i] = '1';
    }

    cout << "Data sent: ";
    for (int i = n; i >= 1; i--)
        cout << code[i];

    // RECEIVER SIDE
    cout << "\nEnter received bits: ";

    int error = 0;

    for (int i = n; i >= 1; i--)
    {
        cin >> code[i];

        if (code[i] == '1')
            error ^= i;
    }

    if (error == 0)
        cout << "No error";
    else if (error <= n)
    {
        cout << "Error at position: " << error;

        if (code[error] == '1')
            code[error] = '0';
        else
            code[error] = '1';
    }
    else
    {
        cout << "Cannot correct error";
        return 0;
    }

    cout << "\nCorrected code: ";
    for (int i = n; i >= 1; i--)
        cout << code[i];

    return 0;
}