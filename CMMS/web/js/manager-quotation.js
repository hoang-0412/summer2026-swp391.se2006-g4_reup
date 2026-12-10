document.addEventListener("DOMContentLoaded", () => {

    console.log("Quotation Management Loaded");

    const searchInput =
        document.querySelector(".search-box input");

    searchInput.addEventListener("keyup", () => {

        const keyword =
            searchInput.value.toLowerCase();

        const rows =
            document.querySelectorAll("tbody tr");

        rows.forEach(row => {

            const text =
                row.innerText.toLowerCase();

            row.style.display =
                text.includes(keyword)
                    ? ""
                    : "none";
        });

    });

});