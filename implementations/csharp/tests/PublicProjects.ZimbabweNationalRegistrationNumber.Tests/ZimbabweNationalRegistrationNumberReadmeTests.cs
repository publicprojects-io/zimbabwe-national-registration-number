// The README's code examples, run as tests so that the README cannot drift from the code.
// Generated from the same snippets as the README.
using System.Linq;
using Xunit;

namespace PublicProjects.Tests;

public class ZimbabweNationalRegistrationNumberReadmeTests
{
    /// <summary>README: 1. Validate what the user typed</summary>
    [Fact]
    public void Tutorial1()
    {
        var typed = "63-123456B78";
        if (ZimbabweNationalRegistrationNumber.Validate(typed) is null)
        {
            // Accept the value.
        }
        Assert.True(ZimbabweNationalRegistrationNumber.IsValid(typed));
    }

    /// <summary>README: 2. Tell the user what is wrong</summary>
    [Fact]
    public void Tutorial2()
    {
        static string Message(ZimbabweNationalRegistrationNumberError error) => error switch
        {
                ZimbabweNationalRegistrationNumberError.Characters => "This number contains characters that are not allowed.",
                ZimbabweNationalRegistrationNumberError.Length => "This number has the wrong number of characters.",
                ZimbabweNationalRegistrationNumberError.Checksum => "This number looks mistyped: its check digit does not match.",
                ZimbabweNationalRegistrationNumberError.Date => "The date of birth in this number is not a real date.",
                ZimbabweNationalRegistrationNumberError.Structure => "This number does not follow the issuing rules.",
            _ => "This number is not valid.",
        };

        var error = ZimbabweNationalRegistrationNumber.Validate("\u00a73-123456B78");
        Assert.Equal("This number contains characters that are not allowed.", error is { } e ? Message(e) : "");
    }

    /// <summary>README: 3. Keep the validated value</summary>
    [Fact]
    public void Tutorial3()
    {
        static string Record(ZimbabweNationalRegistrationNumber id) => $"stored {id.Value.Length} characters";

        var id = ZimbabweNationalRegistrationNumber.Parse("63-123456B78");
        Assert.Equal("63123456B78", id.Value);
        Assert.Equal("stored 11 characters", Record(id));
    }

    /// <summary>README: 4. Normalize before storing</summary>
    [Fact]
    public void Tutorial4()
    {
        Assert.Equal("63123456B78", ZimbabweNationalRegistrationNumber.Compact("63-123456B78"));
    }

    /// <summary>README: 5. Check many values at once</summary>
    [Fact]
    public void Tutorial5()
    {
        string[] inputs = ["63-123456B78", "\u00a73-123456B78", ""];
        var accepted = inputs.Where(ZimbabweNationalRegistrationNumber.IsValid).ToArray();
        Assert.Equal(new[] { "63-123456B78" }, accepted);

        var problems = inputs.Select(ZimbabweNationalRegistrationNumber.Validate).Where(error => error is not null).ToArray();
        Assert.Equal(2, problems.Length);
    }

    /// <summary>README: 6. Catch an invalid value</summary>
    [Fact]
    public void Tutorial6()
    {
        var thrown = Assert.Throws<ZimbabweNationalRegistrationNumberException>(() => ZimbabweNationalRegistrationNumber.Parse("\u00a73-123456B78"));
        Assert.Equal(ZimbabweNationalRegistrationNumberError.Characters, thrown.Error);
        Assert.False(ZimbabweNationalRegistrationNumber.TryParse("\u00a73-123456B78", out _));
    }
}
