using HealthCareApp.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace HealthCareApp.Controllers;

/// <summary>
/// Manages medical specializations. Configure authentication/authorization before exposing write endpoints publicly.
/// </summary>
[Route("api/[controller]")]
[ApiController]
public class SpecializationsController : ControllerBase
{
    private readonly HealthcareContext _context;

    public SpecializationsController(HealthcareContext context)
    {
        _context = context;
    }

    [HttpGet]
    public async Task<ActionResult<IEnumerable<Specialization>>> GetSpecializations()
    {
        return await _context.Specializations.AsNoTracking().ToListAsync();
    }

    [HttpGet("{id:int}")]
    public async Task<ActionResult<Specialization>> GetSpecialization(int id)
    {
        var specialization = await _context.Specializations.FindAsync(id);
        return specialization is null ? NotFound() : specialization;
    }

    [HttpPut("{id:int}")]
    public async Task<IActionResult> PutSpecialization(int id, [FromBody] SpecializationUpdateRequest request)
    {
        if (string.IsNullOrWhiteSpace(request.Name))
        {
            return BadRequest("Specialization name is required.");
        }

        var existing = await _context.Specializations.FindAsync(id);
        if (existing is null)
        {
            return NotFound();
        }

        existing.Specialization1 = request.Name.Trim();
        await _context.SaveChangesAsync();
        return NoContent();
    }

    [HttpPost]
    public async Task<ActionResult<Specialization>> PostSpecialization([FromBody] SpecializationUpdateRequest request)
    {
        if (string.IsNullOrWhiteSpace(request.Name))
        {
            return BadRequest("Specialization name is required.");
        }

        var specialization = new Specialization { Specialization1 = request.Name.Trim() };
        _context.Specializations.Add(specialization);
        await _context.SaveChangesAsync();

        return CreatedAtAction(nameof(GetSpecialization), new { id = specialization.Spid }, specialization);
    }

    [HttpDelete("{id:int}")]
    public async Task<IActionResult> DeleteSpecialization(int id)
    {
        var specialization = await _context.Specializations.FindAsync(id);
        if (specialization is null)
        {
            return NotFound();
        }

        _context.Specializations.Remove(specialization);
        await _context.SaveChangesAsync();
        return NoContent();
    }
}

public record SpecializationUpdateRequest(string Name);
