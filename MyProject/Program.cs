using System; // we specify this so we don't have to user System every time we invoke a system operation like in line 9

namespace HelloWorld
{
    class Program
    {
        static void Main(string[] args)
        {
            const int myNum = 5; // const means unchangeble and read only
            long myLNum = 15000000000L;
            // double myDoubleNum = 5.99;
            double myDoubleNum = 5.99D; // for some reason this one also works with D
            float myFNum = 5.75F;
            char myLetter = 'D';
            bool myBool = true;
            string myText = "Hello";
            Console.WriteLine(myNum); //equivalent of system.out.println in java
            Console.WriteLine(myLNum);
            Console.WriteLine(myDoubleNum);
            Console.WriteLine(myFNum);
            Console.WriteLine(myLetter);
            Console.WriteLine(myBool);
            Console.WriteLine(myText + " " + myDoubleNum);

            // Scientific notation nums
            float f1 = 35e3F;
            double d1 = 12E4D;
            Console.WriteLine(f1);
            Console.WriteLine(d1);

            Console.WriteLine(IntCasting(myDoubleNum));

            string txt = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
            Console.WriteLine("The length of the txt string is: " + txt.Length);

            string txt2 = "Hello World";
            Console.WriteLine(txt2.ToUpper());   // Outputs "HELLO WORLD"
            Console.WriteLine(txt2.ToLower());   // Outputs "hello world"

            Console.WriteLine("Enter your age:");
            int age = Convert.ToInt32(Console.ReadLine());
            // Console.WriteLine("Your age is: " + age);

            Console.WriteLine("Enter username:");
            string userName = Convert.ToString(Console.ReadLine());
            // Console.WriteLine("Username is: " + userName);

            bool adult = false;
            if (age >= 18){
                adult = true;
            }

            string access = "LIMITED";
            if (adult){
                access = "FULL";
            }
            
            string greeting = $"Hello {userName} you have {access} access";
            Console.WriteLine(greeting);
        }

        static int IntCasting(double x)
        {
            return (int)x;
        }
    }
}
